package dlhk.go.idn.ui.general.home.menus.component

import android.content.Context
import androidx.recyclerview.widget.GridLayoutManager
import dlhk.go.idn.base.BaseViewHolder
import dlhk.go.idn.databinding.ContainerItemMenusBinding
import dlhk.go.idn.models.GeneralHomeMenu
import dlhk.go.idn.ui.general.home.menus.MenusAdapter

class MenusHolder(val binding: ContainerItemMenusBinding,
                  val context: Context
) : BaseViewHolder<GeneralHomeMenu>(binding.root) {
    private lateinit var menusAdapter: MenusAdapter
    override fun bind(item: GeneralHomeMenu) {

    }

    fun initRecyclerView(menus: List<GeneralHomeMenu>, mListener: MenusListener) {

        menusAdapter = MenusAdapter(menus, object : MenusListener {
            override fun onItemClick(item: GeneralHomeMenu) {
                mListener.onItemClick(item)
            }
        })
        binding.recyclerView.apply {
            layoutManager = GridLayoutManager(context, 4)
            adapter = menusAdapter
        }
    }
}