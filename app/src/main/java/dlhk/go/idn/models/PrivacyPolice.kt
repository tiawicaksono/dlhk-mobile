package dlhk.go.idn.models

import dlhk.go.idn.configs.ApplicationSystem


class PrivacyPolice (
    var applicationSystem: ApplicationSystem?,
    var data: PrivacyPoliceData?
)

class PrivacyPoliceData(
    var url: String?
)