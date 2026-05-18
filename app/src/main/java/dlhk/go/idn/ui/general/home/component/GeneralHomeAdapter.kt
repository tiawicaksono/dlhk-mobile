package dlhk.go.idn.ui.general.home.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import dlhk.go.idn.R
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ContainerItemHighlightBinding
import dlhk.go.idn.databinding.ContainerItemMenusBinding
import dlhk.go.idn.databinding.ContainerItemNewsBinding
import dlhk.go.idn.databinding.ContainerItemWelcomeBinding
import dlhk.go.idn.models.GeneralHome
import dlhk.go.idn.models.GeneralHomeMenu
import dlhk.go.idn.models.Information
import dlhk.go.idn.models.MUser
import dlhk.go.idn.ui.general.home.highlight.component.HighlightHolder
import dlhk.go.idn.ui.general.home.highlight.component.HighlightListener
import dlhk.go.idn.ui.general.home.menus.component.MenusHolder
import dlhk.go.idn.ui.general.home.menus.component.MenusListener
import dlhk.go.idn.ui.general.home.news.component.NewsHolder
import dlhk.go.idn.ui.general.home.news.component.NewsListener
import dlhk.go.idn.ui.general.home.welcome.component.ItemWelcomeHolder

class GeneralHomeAdapter(private val user: MUser?,
                         private val dataSet: List<GeneralHome>,
                         private val supportFragmentManager: FragmentManager,
                         private var slideShow: Boolean,
                         private val mListener: GeneralHomeListener) :
    RecyclerView.Adapter<BaseViewHolder<*>>() {
    companion object {
        private const val TYPE_WELCOME = 0
        private const val TYPE_HIGHLIGHT = 1
        private const val TYPE_MENUS = 2
        private const val TYPE_NEWS = 3
    }

    fun stopSlide() {
        slideShow = false
        println("STOP")
        notifyDataSetChanged()
    }

    fun startSlide() {
        slideShow = true
        println("START $slideShow")
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (dataSet[position].type) {
            GeneralHome.TYPE_WELCOME -> TYPE_WELCOME
            GeneralHome.TYPE_HIGHLIGHT -> TYPE_HIGHLIGHT
            GeneralHome.TYPE_MENUS -> TYPE_MENUS
            GeneralHome.TYPE_NEWS -> TYPE_NEWS
            else -> throw IllegalArgumentException("Invalid type of data $position")
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        return when (viewType) {
            TYPE_WELCOME -> {
                val binding: ContainerItemWelcomeBinding = DataBindingUtil.inflate(
                    LayoutInflater.from(parent.context),
                    R.layout.container_item_welcome, parent, false)
                ItemWelcomeHolder(binding, parent.context) }
            TYPE_HIGHLIGHT -> {
                val binding: ContainerItemHighlightBinding = DataBindingUtil.inflate(
                    LayoutInflater.from(parent.context),
                    R.layout.container_item_highlight, parent, false)
                HighlightHolder(binding, parent.context) }
            TYPE_MENUS -> {
                val binding: ContainerItemMenusBinding = DataBindingUtil.inflate(
                    LayoutInflater.from(parent.context),
                    R.layout.container_item_menus, parent, false)
                MenusHolder(binding, parent.context)
               }
            TYPE_NEWS -> {
                val binding: ContainerItemNewsBinding = DataBindingUtil.inflate(
                    LayoutInflater.from(parent.context),
                    R.layout.container_item_news, parent, false)
                NewsHolder(binding, parent.context)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun getItemCount(): Int {
        return dataSet.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        val element = dataSet[position]
        when(holder) {
            is ItemWelcomeHolder -> {
                user?.let {
                    holder.bind(it)
                }
            }
            is HighlightHolder -> {
                element.highlights.let {
                    holder.initRecyclerView(it, object : HighlightListener{
                        override fun onItemClick(item: Information, position: Int) {
                            mListener.onItemHighlightClick(item, position)
                        }
                    })
                }
            }
            is MenusHolder -> {
                holder.initRecyclerView(element.menus, object : MenusListener {
                    override fun onItemClick(item: GeneralHomeMenu) {
                        mListener.onMenuCLick(item)
                    }

                })
            }

            is NewsHolder -> {
                holder.initRecyclerView(element.news, object : NewsListener {
                    override fun seeAll() {
                        mListener.onSeeAllNewsClick()
                    }
                    override fun onItemClick(item: Information, position: Int) {
                        mListener.onItemNewsClick(item, position)
                    }

                })
            }

        }
    }

}