package dlhk.go.idn.ui.app.user

import dlhk.go.idn.models.MUser

interface ManagementUserListener {
    fun onClick(user: MUser)
}
