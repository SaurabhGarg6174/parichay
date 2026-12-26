// Turns any photo the user picks into a JPEG the server accepts, small enough to upload quickly.

const MAX_SIDE = 1600;
const QUALITY = 0.85;
const UNREADABLE = 'This file could not be read as a photo. Please choose a different picture.';

// Most browsers cannot open HEIC, the iPhone camera format. Phones often give it no type at all.
const isHeic = (file: File) => /image\/hei[cf]/i.test(file.type) || /\.(heic|heif)$/i.test(file.name);

async function decode(file: File): Promise<ImageBitmap> {
    try {
        return await createImageBitmap(file);
    } catch {
        if (!isHeic(file)) throw new Error(UNREADABLE);
    }
    try {
        // Loaded only when needed: the converter is large.
        const { heicTo } = await import('heic-to');
        return await createImageBitmap(await heicTo({ blob: file, type: 'image/jpeg', quality: 0.92 }));
    } catch {
        throw new Error(UNREADABLE);
    }
}

export async function toUploadableImage(file: File): Promise<File> {
    const bitmap = await decode(file);
    const scale = Math.min(1, MAX_SIDE / Math.max(bitmap.width, bitmap.height));
    const canvas = document.createElement('canvas');
    canvas.width = Math.round(bitmap.width * scale);
    canvas.height = Math.round(bitmap.height * scale);

    const context = canvas.getContext('2d');
    if (!context) throw new Error(UNREADABLE);
    // JPEG has no transparency; without this, transparent areas turn black.
    context.fillStyle = '#fff';
    context.fillRect(0, 0, canvas.width, canvas.height);
    context.drawImage(bitmap, 0, 0, canvas.width, canvas.height);
    bitmap.close();

    const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve, 'image/jpeg', QUALITY));
    if (!blob) throw new Error(UNREADABLE);
    return new File([blob], 'photo.jpg', { type: 'image/jpeg' });
}
