import * as tf from '@tensorflow/tfjs';
import * as nsfw from 'nsfwjs';
import sharp from 'sharp';

export interface ImageModerationResult {
  isSafe: boolean;
  reason?: string;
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
    modelLoadingPromise = nsfw.load().then((loaded) => {
      nsfwModel = loaded;
      return loaded;
    });
  }

  return modelLoadingPromise;
}

/**
 * Kiểm duyệt tự động buffer hình ảnh xem có chứa nội dung phản cảm / 18+ hay không
 */
export async function moderateImageBuffer(buffer: Buffer): Promise<ImageModerationResult> {
  try {
    const model = await getModel();

    // Chuẩn hóa ảnh: resize 224x224, 3 kênh RGB (loại bỏ alpha channel nếu có)
    const { data, info } = await sharp(buffer)
      .resize(224, 224, { fit: 'cover' })
      .removeAlpha()
      .raw()
      .toBuffer({ resolveWithObject: true });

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
    console.error('[ContentModeration] Lỗi khi phân tích hình ảnh:', error);
    // Nếu có lỗi giải mã ảnh (ví dụ file hỏng), trả về lỗi an toàn
    return {
      isSafe: true, // fallback hoặc ném lỗi nếu cần
    };
  }
}
