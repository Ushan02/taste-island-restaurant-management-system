# Third-Party Asset Licenses

This file records third-party assets currently referenced by the customer
frontend. External photo assets are illustrative and are not representations
of confirmed restaurant locations, dishes, or business operations.

## Local image

| Asset | Path | Original source | Author | License | Attribution | Illustrative |
|---|---|---|---|---|---|---|
| Chicken kottu photo | `public/images/chicken-kottu.jpg` | [Wikimedia Commons: Kotthu s piletinom.JPG](https://commons.wikimedia.org/wiki/File:Kotthu_s_piletinom.JPG) | August Dominus | Public domain, as stated on the Commons file page | No attribution condition is stated on the file page. The source credit is retained in `src/utils/customerPhotos.js`. | Yes |

## Fonts

Loaded from Google Fonts in `src/index.css`:

| Font | Source | Author | License | Attribution |
|---|---|---|---|---|
| DM Sans | [Google Fonts](https://fonts.google.com/specimen/DM+Sans) | DM Sans Project Authors | SIL Open Font License 1.1 ([license text](https://github.com/google/fonts/blob/main/ofl/dmsans/OFL.txt)) | No attribution condition is stated in the license for ordinary use. Preserve license notices if redistributing the font software. |
| Playfair Display | [Google Fonts](https://fonts.google.com/specimen/Playfair+Display) | Playfair Display Project Authors | SIL Open Font License 1.1 ([license text](https://github.com/google/fonts/blob/main/ofl/playfairdisplay/OFL.txt)) | Reserved font name: “Playfair Display”. Preserve license notices if redistributing the font software. |

## Unsplash photos

The application requests remote images from `images.unsplash.com`, mostly
through `customerPhotoUrl()` in `src/utils/customerPhotos.js`. The image IDs
below are the IDs currently referenced by the frontend. The application uses
these images illustratively.

| Unsplash image ID | Referenced as | Author | License and attribution |
|---|---|---|---|
| `photo-1514933651103-005eec06c04b` | Branch image | Pending verification for this specific image | Pending verification |
| `photo-1517248135467-4c7edcad34c4` | Story, branch, and CTA imagery | Pending verification for this specific image | Pending verification |
| `photo-1544145945-f90425340c7e` | Beverage category | Pending verification for this specific image | Pending verification |
| `photo-1547592180-85f173990554` | Hero, offer, and menu background | Pending verification for this specific image | Pending verification |
| `photo-1552566626-52f8b828add9` | Experience and branch imagery | Pending verification for this specific image | Pending verification |
| `photo-1556911220-bff31c812dba` | Experience gallery | Pending verification for this specific image | Pending verification |
| `photo-1559737558-2f5a35f4523b` | Seafood category | Pending verification for this specific image | Pending verification |
| `photo-1563805042-7684c019e1cb` | Dessert category | Pending verification for this specific image | Pending verification |
| `photo-1568901346375-23c9450c58cd` | Burger category | Pending verification for this specific image | Pending verification |
| `photo-1603133872878-684f208fb84b` | Fried rice category and dish | Pending verification for this specific image | Pending verification |
| `photo-1603894584373-5ac82b2ae398` | Curry category, dish, gallery, and menu background | Pending verification for this specific image | Pending verification |
| `photo-1612929633738-8fe44f7ec841` | Noodles category | Pending verification for this specific image | Pending verification |

The image URLs are formed as:

`https://images.unsplash.com/{image-id}?auto=format&fit=crop&w=850&q=82`

Hero and CTA images use responsive or higher-width variants of the same
Unsplash image URLs. Verify each photo's creator and applicable license terms
before production use. This document does not assert a license for any
individual Unsplash image whose source details have not been independently
confirmed.

## Production preparation

The Google Fonts stylesheet and Unsplash photos are external runtime
dependencies. Their reliability, privacy implications, and any local-hosting
requirements should be reviewed as a future production preparation task.
