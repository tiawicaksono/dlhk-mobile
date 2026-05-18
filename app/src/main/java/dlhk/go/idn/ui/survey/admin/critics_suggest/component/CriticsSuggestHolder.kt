package dlhk.go.idn.ui.survey.admin.critics_suggest.component

import android.content.Context
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ItemCriticsSuggestBinding
import dlhk.go.idn.models.CriticsSuggest

class CriticsSuggestHolder(val binding: ItemCriticsSuggestBinding, val context: Context) : BaseViewHolder<CriticsSuggest>(binding.root) {
    override fun bind(item: CriticsSuggest) {
        item.description.let { binding.tvDescription.text = it }
    }
}