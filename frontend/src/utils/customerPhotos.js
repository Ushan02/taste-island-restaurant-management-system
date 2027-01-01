// August Dominus, public domain: https://commons.wikimedia.org/wiki/File:Kotthu_s_piletinom.JPG
export const kottuPhoto = '/images/chicken-kottu.jpg';

export function customerPhotoUrl(photoId) {
    return `https://images.unsplash.com/${photoId}?auto=format&fit=crop&w=850&q=82`;
}

// The image frame keeps its size and background if a remote photo fails.
export function hideUnavailablePhoto(event) {
    event.currentTarget.hidden = true;
}
