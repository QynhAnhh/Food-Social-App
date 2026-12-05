import * as tf from '@tensorflow/tfjs';
import * as nsfw from 'nsfwjs';
import sharp from 'sharp';

/**
 * Lý do kiểm duyệt không thể đưa ra kết luận:
 * - INVALID_IMAGE: tệp không giải mã được thành ảnh (hỏng / giả mạo định dạng)
 * - MODEL_UNAVAILABLE: model AI không tải được hoặc lỗi khi suy luận
 */
export type ModerationFailure = 'INVALID_IMAGE' | 'MODEL_UNAVAILABLE';

export interface ImageModerationResult {
  isSafe: boolean;
  reason?: string;
  failure?: ModerationFailure;
  scores?: {
    porn: number;
    sexy: number;
    hentai: number;
    neutral: number;
    drawing: number;
  };
}

let nsfwModel: nsfw.NSFWJS | null = null;
let modelLoadingPromise: Promise<nsfw.NSFWJS> | null = null;

/**
 * Khởi tạo hoặc lấy model NSFWJS đã cache để tái sử dụng
 */
async function getModel(): Promise<nsfw.NSFWJS> {
  if (nsfwModel) {
    return nsfwModel;
  }

  if (!modelLoadingPromise) {
    modelLoadingPromise = nsfw
      .load()
      .then((loaded) => {
        nsfwModel = loaded;
        return loaded;
      })
      .catch((error) => {
        // Cho phép thử tải lại model ở request sau thay vì giữ mãi Promise bị reject
        modelLoadingPromise = null;
        throw error;
      });
  }

  return modelLoadingPromise;
}

/**
 * Kiểm duyệt tự động buffer hình ảnh xem có chứa nội dung phản cảm / 18+ hay không
 */
export async function moderateImageBuffer(buffer: Buffer): Promise<ImageModerationResult> {
  // Bước 1: giải mã & chuẩn hóa ảnh (resize 224x224, 3 kênh RGB, loại bỏ alpha channel).
  // Ảnh không giải mã được bị TỪ CHỐI (fail-closed) thay vì cho qua.
  let data: Buffer;
  let info: { width: number; height: number };
  try {
    ({ data, info } = await sharp(buffer)
      .resize(224, 224, { fit: 'cover' })
      .removeAlpha()
      .raw()
      .toBuffer({ resolveWithObject: true }));
  } catch (error) {
    console.warn('[ContentModeration] Không giải mã được ảnh:', error);
    return {
      isSafe: false,
      failure: 'INVALID_IMAGE',
      reason: 'Tệp tải lên không phải hình ảnh hợp lệ hoặc đã bị hỏng.',
    };
  }

  // Bước 2: phân loại bằng model nsfwjs
  try {
    const model = await getModel();

    const numChannels = 3;
    const numPixels = info.width * info.height;
    const values = new Int32Array(numPixels * numChannels);

    for (let i = 0; i < numPixels * numChannels; i++) {
      values[i] = data[i];
    }

    const imageTensor = tf.tensor3d(values, [info.height, info.width, numChannels], 'int32');
    const predictions = await model.classify(imageTensor);
    imageTensor.dispose();

    const scoreMap: Record<string, number> = {};
    for (const p of predictions) {
      scoreMap[p.className.toLowerCase()] = p.probability;
    }

    const scores = {
      porn: scoreMap['porn'] || 0,
      sexy: scoreMap['sexy'] || 0,
      hentai: scoreMap['hentai'] || 0,
      neutral: scoreMap['neutral'] || 0,
      drawing: scoreMap['drawing'] || 0,
    };

    // Ngưỡng phát hiện vi phạm:
    // - Porn hoặc Hentai >= 40% (0.4)
    // - Sexy >= 75% (0.75)
    const isPorn = scores.porn >= 0.4;
    const isHentai = scores.hentai >= 0.4;
    const isSexy = scores.sexy >= 0.75;

    if (isPorn || isHentai || isSexy) {
      return {
        isSafe: false,
        reason: 'Hình ảnh chứa nội dung nhạy cảm, khiêu dâm hoặc không phù hợp với tiêu chuẩn cộng đồng.',
        scores,
      };
    }

    return {
      isSafe: true,
      scores,
    };
  } catch (error) {
    console.error('[ContentModeration] Model kiểm duyệt gặp lỗi:', error);
    // Không kết luận được => KHÔNG mặc định an toàn (fail-closed).
    // Tầng lưu trữ quyết định chặn hay cho qua dựa trên cấu hình MODERATION_FAIL_OPEN.
    return {
      isSafe: false,
      failure: 'MODEL_UNAVAILABLE',
      reason: 'Hệ thống kiểm duyệt hình ảnh tạm thời không khả dụng, vui lòng thử lại sau.',
    };
  }
}
