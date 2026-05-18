package dlhk.go.idn.configs
import com.google.gson.JsonObject
import dlhk.go.idn.models.NotificationMessage
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*


interface Services {
    @POST(Url.CHECK_APPS)
    @FormUrlEncoded
    fun checkApps(@Field("androidVersion") version: String): Call<JsonObject>

    @POST(Url.PRIVACY_POLICE)
    @FormUrlEncoded
    fun privacyPolice(@Field("token") token: String = ""): Call<JsonObject>

    @POST(Url.USER_LOGIN)
    @FormUrlEncoded
    fun login(@Field("email") email: String,
              @Field("sandi") password: String,
              @Field("tokenFCM") tokenFCM: String,
              @Field("deviceId") deviceId: String): Call<JsonObject>

    @POST(Url.USER_LOGIN_GOOGLE)
    @FormUrlEncoded
    fun loginGoogle(@Field("email") email: String,
                    @Field("tokenFCM") tokenFCM: String,
                    @Field("deviceId") deviceId: String): Call<JsonObject>

    @POST(Url.USER_REGISTER)
    @FormUrlEncoded
    fun register(@Field("email") email: String,
                 @Field("phoneNumber") phoneNumber: String,
                 @Field("nik") nik: String,
                 @Field("name") name: String): Call<JsonObject>

    @POST(Url.USER_PROFILE)
    @FormUrlEncoded
    fun profile(@Field("token") token: String,
                @Field("id") id: String): Call<JsonObject>

    @POST(Url.USERS)
    @FormUrlEncoded
    fun getUsers(@Field("token") token: String,
                 @Field("keyword") keyword: String): Call<JsonObject>

    @POST(Url.USER_LOGOUT)
    @FormUrlEncoded
    fun logout(@Field("id") id: String): Call<JsonObject>

    @Multipart
    @POST(Url.REPORT_CREATE)
    fun createReport(
        @Part("token") token: RequestBody ,
        @Part("reporter_id") reporter_id:RequestBody ,
        @Part("location") location:RequestBody ,
        @Part("address") address:RequestBody ,
        @Part("description") description:RequestBody ,
        @Part("coordinate") coordinate:RequestBody ,
        @Part file:MultipartBody.Part): Call<JsonObject>

    @POST(Url.REPORT_ALL)
    @FormUrlEncoded
    fun dataPju(@Field("token") token: String,
                @Field("status") status: String,
                @Field("keyword") keyword: String,
                @Field("code") divisionCode: String,
                @Field("current") current: String,
                @Field("date") date: String? = "",
                @Field("orderBy") orderby: String? = DataProvider.DESC): Call<JsonObject>

    @POST(Url.GENERAL_REPORT_ALL)
    @FormUrlEncoded
    fun getGeneralReports(@Field("token") token: String,
                @Field("keyword") keyword: String,
                @Field("current") current: String,
                @Field("orderBy") orderby: String? = DataProvider.DESC): Call<JsonObject>

    @POST(Url.REPORT_ADMIN_DIVISION)
    @FormUrlEncoded
    fun dataAdminDivision(@Field("token") token: String,
                          @Field("status") status: String,
                          @Field("keyword") keyword: String,
                          @Field("current") current: String,
                          @Field("code") divisionCode: String,
                          @Field("date") date: String? = "",
                          @Field("orderBy") orderBy: String? = DataProvider?.DESC): Call<JsonObject>

    @POST(Url.FORWARD_TO)
    @FormUrlEncoded
    fun forwardTo(@Field("token") token: String,
                        @Field("id") id: String,
                        @Field("code") code: String,
                        @Field("to") to: String,
                        @Field("description") description: String): Call<JsonObject>

    @POST(Url.REJECT_COMPLAINT)
    @FormUrlEncoded
    fun rejectComplaint(@Field("token") token: String,
                        @Field("id") id: String,
                        @Field("note") note: String): Call<JsonObject>

    @POST(Url.USER_UPDATE_FCM_TOKEN)
    @FormUrlEncoded
    fun updateFCMToken(@Field("deviceId") id: String,
                       @Field("token") keyword: String): Call<JsonObject>

    @GET(Url.DLHK_PROFIL)
    fun dlhkProfil(): Call<JsonObject>

    @POST(Url.BERITA)
    @FormUrlEncoded
    fun berita(@Field("current") current: String): Call<JsonObject>

    @Multipart
    @POST(Url.CREATE_INFORMATION)
    fun createInfo(
        @Part("token") token:RequestBody ,
        @Part("title") title:RequestBody ,
        @Part("description") description:RequestBody ,
        @Part cover:MultipartBody.Part): Call<JsonObject>

    @GET(Url.DETAIL_BERITA)
    fun detailBerita(
        @Part("id") id:Int
    ): Call<JsonObject>

    @POST(Url.DELETE_INFORMATION)
    @FormUrlEncoded
    fun deleteInfo(
        @Field("token") token:String,
        @Field("id") id:String
    ): Call<JsonObject>

    @Multipart
    @POST(Url.EDIT_INFORMATION)
    fun editInfo(
        @Part("token") token:RequestBody ,
        @Part("id") id:RequestBody ,
        @Part("title") title:RequestBody ,
        @Part("description") description:RequestBody ,
        @Part cover:MultipartBody.Part? = null): Call<JsonObject>

    @POST(Url.ALL_GALLERY)
    @FormUrlEncoded
    fun galeri(
        @Field("token") token:String,
        @Field("current") current:String
    ): Call<JsonObject>

    @POST(Url.DELETE_GALLERY)
    @FormUrlEncoded
    fun deleteGallery(
        @Field("token") token:String,
        @Field("id") id:String
    ): Call<JsonObject>

    @Multipart
    @POST(Url.ADD_IMAGE_GALLERY)
    fun addImageGallery(
        @Part("token") token:RequestBody ,
        @Part("idUser") idUser:RequestBody ,
        @Part file:MultipartBody.Part): Call<JsonObject>

    @POST(Url.COMPLETE_REQUIRE_DATA)
    @FormUrlEncoded
    fun completeRequireData(
        @Field("id") id:Int,
        @Field("token") token:String,
        @Field("name") name:String,
        @Field("nik") nik:String,
        @Field("phoneNumber") phoneNumber:String
    ): Call<JsonObject>

    @POST(Url.USER_DETAIL)
    @FormUrlEncoded
    fun userDetail(
        @Field("id") id:Int,
        @Field("token") token:String
    ): Call<JsonObject>

    @POST(Url.USER_EDIT)
    @FormUrlEncoded
    fun userEdit(
        @Field("id") id:Int,
        @Field("token") token:String,
        @Field("name") name:String,
        @Field("nik") nik:String,
        @Field("phone_number") phoneNumber:String,
        @Field("email") email:String
    ): Call<JsonObject>

    @POST(Url.CHANGE_PASSWORD)
    @FormUrlEncoded
    fun changePassword(
        @Field("id") id:Int,
        @Field("token") token:String,
        @Field("new_password") newPassword:String,
        @Field("old_password") oldPassword:String
    ): Call<JsonObject>

    @POST(Url.DASHBOARD)
    @FormUrlEncoded
    fun dashboard(
        @Field("token") token:String,
        @Field("role") role:String,
        @Field("code") code:String
    ): Call<JsonObject>

    @POST(Url.DIVISION)
    @FormUrlEncoded
    fun division(
        @Field("token") token:String
    ): Call<JsonObject>

    @POST(Url.REF_SUB_DIVISION)
    @FormUrlEncoded
    fun refSubDivision(
        @Field("token") token:String,
        @Field("divisionCode") divisionCode:String
    ): Call<JsonObject>

    @POST("/fcm/send")
    open fun sendMessage(
        @Header("Authorization") token: String?,
        @Body message: NotificationMessage?
    ): Call<JsonObject>

    //    DIVISION
    @POST(Url.ACTIVITY)
    @FormUrlEncoded
    fun activities(@Field("token") token: String,
                   @Field("status") status: String,
                   @Field("divisionCode") divisionCode: String,
                   @Field("keyword") keyword: String,
                   @Field("current") current: String): Call<JsonObject>

    @POST(Url.ACTIVITY_PROCESS)
    @FormUrlEncoded
    fun activityProcess(@Field("token") token: String,
                   @Field("id") id: String,
                   @Field("deadline") deadline: String): Call<JsonObject>

    @POST(Url.ACTIVITY_BACK_TO_OPEN)
    @FormUrlEncoded
    fun activityBackToOpen(@Field("token") token: String,
                   @Field("id") status: String): Call<JsonObject>

    @Multipart
    @POST(Url.ACTIVITY_FINISH)
    fun activityFinish(
        @Part("token") token: RequestBody ,
        @Part("id") id:RequestBody ,
        @Part("finish_at") date:RequestBody ,
        @Part("finish_note") note:RequestBody ,
        @Part file:MultipartBody.Part): Call<JsonObject>

    @POST(Url.RETURN_TO_ADMIN)
    @FormUrlEncoded
    fun returnToAdmin(
        @Field("token") token:String,
        @Field("id") id:String,
        @Field("note") note:String
    ): Call<JsonObject>

//    HIGHLIGHT
    @POST(Url.HIGHLIGHT_ALL)
    @FormUrlEncoded
    fun highlights(@Field("token") token: String): Call<JsonObject>

    @Multipart
    @POST(Url.HIGHLIGHT_CREATE)
    fun createHighlight(
        @Part("token") token:RequestBody ,
        @Part("link") link:RequestBody ,
        @Part cover:MultipartBody.Part? = null): Call<JsonObject>

    @Multipart
    @POST(Url.HIGHLIGHT_EDIT)
    fun editHighlight(
        @Part("token") token:RequestBody ,
        @Part("id") id:RequestBody ,
        @Part("highlight") highlight:RequestBody ,
        @Part("link") link:RequestBody): Call<JsonObject>

    @POST(Url.HIGHLIGHT_DELETE)
    @FormUrlEncoded
    fun highlightDelete(
        @Field("token") token: String,
        @Field("id") id: Int): Call<JsonObject>

    //    Notification
    @POST(Url.NOTIFICATION_ALL)
    @FormUrlEncoded
    fun getNotification(@Field("token") token: String,
                        @Field("user_id") user_id: Int,
                        @Field("current") current: String,
                        @Field("be_read") be_read: Boolean): Call<JsonObject>

    @POST(Url.NOTIFICATION_READ)
    @FormUrlEncoded
    fun notificationRead(@Field("token") token: String,
                         @Field("id") id: Int): Call<JsonObject>

    @POST(Url.REPORT_DETAIL+"/{id}")
    @FormUrlEncoded
    fun getReportDetail(
        @Path("id") id: String,
        @Field("token") token: String): Call<JsonObject>

    @POST(Url.GET_QUESTION_SURVEY)
    @FormUrlEncoded
    fun getQuestionSurvey(
        @Field("token") token: String): Call<JsonObject>

    @POST(Url.SURVEY_RESULT)
    @FormUrlEncoded
    fun getSurveyResult(
        @Field("token") token: String): Call<JsonObject>

    @POST(Url.SUBMIT_SURVEY)
    @FormUrlEncoded
    fun submitSurvey(
        @Field("token") token: String,
        @Field("user_id") user_id: Int,
        @Field("question_code") question_code: Int,
        @Field("answer_code") answer_code: Int): Call<JsonObject>

    @POST(Url.GET_CRITICS_SUGGEST)
    @FormUrlEncoded
    fun getCriticsSuggest(
        @Field("token") token: String,
        @Field("current") current: Int): Call<JsonObject>

    @POST(Url.SUBMIT_CRITICS_SUGGEST)
    @FormUrlEncoded
    fun submitCriticsSuggest(
        @Field("token") token: String,
        @Field("user_id") user_id: Int,
        @Field("description") description: String): Call<JsonObject>


    @POST(Url.GET_PARKS)
    @FormUrlEncoded
    fun getParks(
        @Field("token") token: String,
        @Field("current") current: Int): Call<JsonObject>

    @POST(Url.GET_PARK_TYPES)
    @FormUrlEncoded
    fun getParkTypes(
        @Field("token") token: String): Call<JsonObject>

    @POST(Url.GET_PARK_CREATE)
    @FormUrlEncoded
    fun createPark(
        @Field("token") token: String,
        @Field("name") name: String,
        @Field("location") location: String,
        @Field("type") type: String,
        @Field("large") large: Double,
        @Field("region") region: String): Call<JsonObject>

    @POST(Url.GET_PARK_UPDATE)
    @FormUrlEncoded
    fun updatePark(
        @Field("token") token: String,
        @Field("id") id: Int,
        @Field("name") name: String,
        @Field("location") location: String,
        @Field("type") type: String,
        @Field("large") large: Double,
        @Field("region") region: String): Call<JsonObject>

    @POST(Url.GET_PARK_DELETE)
    @FormUrlEncoded
    fun deletePark(
        @Field("token") token: String,
        @Field("id") id: Int): Call<JsonObject>

    @POST(Url.GET_DLHK_RESPONSE)
    @FormUrlEncoded
    fun getDLHKResponse(
        @Field("token") token: String,
        @Field("current") current: Int,
        @Field("orderBy") orderBy: String = "DESC"): Call<JsonObject>

    @GET(Url.DLHK_SERVICE)
    fun getDLHKService(): Call<JsonObject>

    @POST(Url.DLHK_SERVICE_CREATE)
    @FormUrlEncoded
    fun createDlhkService(
        @Field("token") token: String,
        @Field("name") current: String,
        @Field("url") orderBy: String ): Call<JsonObject>

    @POST(Url.DLHK_SERVICE_UPDATE)
    @FormUrlEncoded
    fun updateDlhkService(
        @Field("token") token: String,
        @Field("id") id: Int,
        @Field("name") current: String,
        @Field("url") url: String ): Call<JsonObject>

    @POST(Url.DLHK_SERVICE_DELETE)
    @FormUrlEncoded
    fun deleteDlhkService(
        @Field("token") token: String,
        @Field("id") id: Int): Call<JsonObject>

}