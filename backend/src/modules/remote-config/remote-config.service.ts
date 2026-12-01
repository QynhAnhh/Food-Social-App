import { firebaseRemoteConfig } from '../../config/firebase';

export interface RemoteConfigData {
  versionNumber: number | string | null;
  config: Record<string, string>;
}

export interface UpdateRemoteConfigParamInput {
  key: string;
  value: string | number | boolean;
  description?: string;
}

export interface UpdateRemoteConfigParamResult {
  versionNumber: number | string | null;
  key: string;
  value: string;
}

/**
 * Lấy toàn bộ cấu hình từ xa (Remote Config) hiện tại
 */
export async function getRemoteConfigService(): Promise<RemoteConfigData> {
  const template = await firebaseRemoteConfig.getTemplate();
  const config: Record<string, string> = {};

  for (const [key, param] of Object.entries(template.parameters)) {
    const defaultVal = param.defaultValue as { value?: string } | undefined;
    if (defaultVal?.value !== undefined) {
      config[key] = defaultVal.value;
    }
  }

  return {
    versionNumber: template.version?.versionNumber ?? null,
    config,
  };
}

/**
 * Cập nhật một tham số và publish template mới lên Firebase Remote Config
 */
export async function updateRemoteConfigParamService(
  input: UpdateRemoteConfigParamInput,
): Promise<UpdateRemoteConfigParamResult> {
  const { key, value, description } = input;
  const template = await firebaseRemoteConfig.getTemplate();

  template.parameters[key] = {
    defaultValue: { value: String(value) },
    ...(description ? { description } : {}),
  };

  const validated = await firebaseRemoteConfig.validateTemplate(template);
  const published = await firebaseRemoteConfig.publishTemplate(validated);

  return {
    versionNumber: published.version?.versionNumber ?? null,
    key,
    value: String(value),
  };
}
