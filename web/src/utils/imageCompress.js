const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'image/webp'];

function loadImageFromFile(file) {
  return new Promise((resolve, reject) => {
    const url = URL.createObjectURL(file);
    const img = new Image();
    img.onload = () => {
      URL.revokeObjectURL(url);
      resolve(img);
    };
    img.onerror = () => {
      URL.revokeObjectURL(url);
      reject(new Error('تعذر قراءة الصورة المختارة.'));
    };
    img.src = url;
  });
}

function canvasToBlob(canvas, type, quality) {
  return new Promise((resolve) => {
    canvas.toBlob((blob) => resolve(blob), type, quality);
  });
}

/**
 * Resizes and compresses an image on the client (phone/desktop) before uploading to R2.
 * Outputs WebP when supported (or JPEG fallback), max width 1200px, targeting fast mobile loading.
 */
export async function compressImageForUpload(file, { maxWidth = 1200, maxHeight = 1200, quality = 0.78 } = {}) {
  if (!file || !ALLOWED_TYPES.includes(file.type)) {
    throw new Error('يرجى اختيار صورة بصيغة JPG أو PNG أو WebP فقط.');
  }

  const img = await loadImageFromFile(file);
  let { naturalWidth: width, naturalHeight: height } = img;

  if (width > maxWidth || height > maxHeight) {
    const ratio = Math.min(maxWidth / width, maxHeight / height);
    width = Math.max(1, Math.round(width * ratio));
    height = Math.max(1, Math.round(height * ratio));
  }

  const canvas = document.createElement('canvas');
  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');
  if (!ctx) {
    throw new Error('المتصفح لا يدعم معالجة الصور حالياً.');
  }
  ctx.drawImage(img, 0, 0, width, height);

  let blob = await canvasToBlob(canvas, 'image/webp', quality);
  let ext = 'webp';
  if (!blob || blob.type !== 'image/webp') {
    blob = await canvasToBlob(canvas, 'image/jpeg', quality);
    ext = 'jpg';
  }
  if (!blob) {
    throw new Error('فشل ضغط الصورة.');
  }

  // If still > 1.5 MB, re-compress slightly lower
  if (blob.size > 1.5 * 1024 * 1024) {
    const retry = await canvasToBlob(canvas, blob.type, 0.62);
    if (retry && retry.size < blob.size) blob = retry;
  }

  const compressedFile = new File([blob], `cover.${ext}`, { type: blob.type });
  const previewUrl = URL.createObjectURL(compressedFile);

  return {
    file: compressedFile,
    previewUrl,
    originalBytes: file.size,
    compressedBytes: compressedFile.size,
    width,
    height,
    mime: compressedFile.type,
  };
}

export function formatBytesKb(bytes) {
  if (!bytes || bytes <= 0) return '0 KB';
  if (bytes >= 1024 * 1024) return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
  return `${Math.max(1, Math.round(bytes / 1024))} KB`;
}
