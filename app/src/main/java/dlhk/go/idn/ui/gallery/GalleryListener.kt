package dlhk.go.idn.ui.gallery

import dlhk.go.idn.models.Galeri

interface GalleryListener {
    fun onItemClick(gallery: Galeri)
    fun onDelete(gallery: Galeri)
}