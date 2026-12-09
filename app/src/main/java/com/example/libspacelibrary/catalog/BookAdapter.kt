package com.example.libspacelibrary.catalog

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.libspacelibrary.R
import java.util.Locale

class BookAdapter(
    private val onDetailClick: (Book) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    private var books: List<Book> = emptyList()

    // Memperbarui data buku
    fun submitList(newBooks: List<Book>) {
        books = newBooks.toList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BookViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_book, parent, false)

        return BookViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: BookViewHolder,
        position: Int
    ) {
        holder.bind(books[position], onDetailClick)
    }

    override fun getItemCount(): Int {
        return books.size
    }

    // ================= VIEW HOLDER =================

    class BookViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        private val ivBookCover =
            itemView.findViewById<ImageView>(R.id.ivBookCover)

        private val tvBookFormat =
            itemView.findViewById<TextView>(R.id.tvBookFormat)

        private val tvAvailability =
            itemView.findViewById<TextView>(R.id.tvAvailability)

        private val tvBookRating =
            itemView.findViewById<TextView>(R.id.tvBookRating)

        private val tvReviewCount =
            itemView.findViewById<TextView>(R.id.tvReviewCount)

        private val tvBookTitle =
            itemView.findViewById<TextView>(R.id.tvBookTitle)

        private val tvBookAuthor =
            itemView.findViewById<TextView>(R.id.tvBookAuthor)

        private val btnBookDetail =
            itemView.findViewById<View>(R.id.btnBookDetail)

        // ================= BIND DATA =================

        fun bind(
            book: Book,
            onDetailClick: (Book) -> Unit
        ) {

            // Cover buku
            ivBookCover.setImageResource(book.coverResId)

            // Format buku
            tvBookFormat.text = book.formats.joinToString(" / ")
                .ifBlank { "Format belum diatur" }

            // Status ketersediaan
            if (book.availableFormats.isNotEmpty()) {

                tvAvailability.text = "Tersedia"

                tvAvailability.setBackgroundColor(
                    Color.parseColor("#EAF3B2")
                )

                tvAvailability.setTextColor(
                    Color.parseColor("#434A1A")
                )

            } else {

                tvAvailability.text = "Sedang Dipinjam"

                tvAvailability.setBackgroundColor(
                    Color.parseColor("#FEE2E2")
                )

                tvAvailability.setTextColor(
                    Color.parseColor("#991B1B")
                )
            }

            // Rating
            tvBookRating.text = if (book.rating > 0) {
                "★ " + String.format(
                    Locale.getDefault(),
                    "%.1f",
                    book.rating
                )
            } else {
                "★ —"
            }

            // Jumlah ulasan
            tvReviewCount.text = if (book.reviewCount > 0) {
                "(${book.reviewCount} ulasan)"
            } else {
                "Belum ada ulasan"
            }

            // Judul dan penulis
            tvBookTitle.text = book.title
            tvBookAuthor.text = book.author

            // Tombol detail
            btnBookDetail.setOnClickListener {
                onDetailClick(book)
            }
        }
    }
}
