package com.ideawork.aienglish

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.ideawork.aienglish.databinding.ItemMessageBinding
import com.google.android.material.snackbar.Snackbar

class ChatAdapter(
    private val onRepeat: (Message) -> Unit
) : RecyclerView.Adapter<ChatAdapter.MessageViewHolder>() {

    private val messages = mutableListOf<Message>()

    fun addMessage(message: Message) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    fun clear() {
        messages.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val binding = ItemMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MessageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    inner class MessageViewHolder(
        private val binding: ItemMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message) {
            // 设置气泡布局对齐 - 使用 margin 而不是 gravity
            val layoutParams = binding.card.layoutParams as ViewGroup.MarginLayoutParams
            val density = binding.root.context.resources.displayMetrics.density
            val marginStart = (if (message.role == Message.Role.user) 0 else 16) * density.toInt()
            val marginEnd = (if (message.role == Message.Role.user) 16 else 0) * density.toInt()
            
            if (message.role == Message.Role.user) {
                binding.card.setCardBackgroundColor(binding.root.context.getColor(R.color.bg_secondary))
                layoutParams.marginStart = marginStart
                layoutParams.marginEnd = marginEnd
            } else {
                binding.card.setCardBackgroundColor(binding.root.context.getColor(R.color.bg_primary))
                layoutParams.marginStart = marginStart
                layoutParams.marginEnd = marginEnd
            }
            binding.card.layoutParams = layoutParams

            // 显示内容
            when (message.role) {
                Message.Role.user -> {
                    binding.tvContent.visibility = android.view.View.VISIBLE
                    binding.tvResponse.visibility = android.view.View.GONE
                    binding.tvFeedback.visibility = android.view.View.GONE
                    binding.layoutScore.visibility = android.view.View.VISIBLE
                    binding.tvContent.text = message.content
                    binding.tvPronScore.text = message.pronunciationScore.toString()
                }
                Message.Role.assistant -> {
                    binding.tvContent.visibility = android.view.View.GONE
                    binding.layoutScore.visibility = android.view.View.GONE
                    if (!message.response.isNullOrEmpty()) {
                        binding.tvResponse.visibility = android.view.View.VISIBLE
                        binding.tvResponse.text = message.response
                    } else {
                        binding.tvResponse.visibility = android.view.View.GONE
                    }

                    // 组合反馈
                    val feedback = buildFeedback(message)
                    if (feedback.isNotEmpty()) {
                        binding.tvFeedback.visibility = android.view.View.VISIBLE
                        binding.tvFeedback.text = feedback
                    } else {
                        binding.tvFeedback.visibility = android.view.View.GONE
                    }
                }
            }

            // 操作按钮点击
            binding.btnRepeat.setOnClickListener {
                onRepeat(message)
            }

            binding.btnCopy.setOnClickListener {
                copyToClipboard(it.context, message)
                Snackbar.make(it, "已复制", Snackbar.LENGTH_SHORT).show()
            }

            binding.btnFavorite.setOnClickListener {
                // TODO: 收藏功能
                message.isFavorited = !message.isFavorited
                binding.btnFavorite.text = if (message.isFavorited) "已收藏" else "收藏"
                notifyItemChanged(adapterPosition)
            }
        }

        private fun buildFeedback(message: Message): String {
            val sb = StringBuilder()
            if (!message.grammar.isNullOrEmpty()) sb.append(message.grammar + "\n\n")
            if (!message.pronunciation.isNullOrEmpty()) sb.append(message.pronunciation + "\n\n")
            if (!message.vocabulary.isNullOrEmpty()) sb.append(message.vocabulary + "\n\n")
            if (!message.nextPractice.isNullOrEmpty()) sb.append(message.nextPractice)
            return sb.toString().trim()
        }

        private fun copyToClipboard(context: Context, message: Message) {
            val text = when (message.role) {
                Message.Role.user -> message.content
                Message.Role.assistant -> message.response ?: message.content
            }
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("text", text)
            clipboard.setPrimaryClip(clip)
        }
    }
}
