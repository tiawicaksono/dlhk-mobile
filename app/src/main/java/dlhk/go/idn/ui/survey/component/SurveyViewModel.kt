package dlhk.go.idn.ui.survey.component

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.google.gson.JsonObject
import dlhk.go.idn.base.BaseViewModel
import dlhk.go.idn.component.Alert
import dlhk.go.idn.configs.InternetConnection
import dlhk.go.idn.configs.Repository
import dlhk.go.idn.configs.SessionManager
import dlhk.go.idn.models.QuestionSurvey
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SurveyViewModel: BaseViewModel() {
    private var questions : MutableList<QuestionSurvey> = mutableListOf()
    private var questionPosition: Int = -1
    private var _reqQuestionSurvey: MutableLiveData<Response<JsonObject>> = MutableLiveData()
    private var _reqSubmitCriticsSuggest: MutableLiveData<Response<JsonObject>> = MutableLiveData()

    fun setQuestions(questions: MutableList<QuestionSurvey>) {
        this.questions = questions
    }

    fun getQuestions() : MutableList<QuestionSurvey> {
        return questions
    }

    fun setQuestionPosition(position: Int) {
        this.questionPosition = position
    }

    fun getQuestionPosition() : Int {
        return questionPosition
    }



    fun getQuestionSurvey() : MutableLiveData<Response<JsonObject>> {
        return  _reqQuestionSurvey
    }

    fun getSubmitCriticsSuggest() : MutableLiveData<Response<JsonObject>> {
        return  _reqSubmitCriticsSuggest
    }
    /**
     * Api
     * */

    fun apiSurveyQuestion() {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            val postRepository = Repository.create()
            postRepository.getQuestionSurvey(
                SessionManager.getToken(getActivity()).toString())
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getQuestionSurvey().postValue(response)
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiSubmit(questionCode: Int, answerCode: Int) {
        if (InternetConnection.checkConnection(getActivity())){
            var userId = 0;
            SessionManager.getUser(getActivity())?.id?.let { userId = it }
            val postRepository = Repository.create()
            postRepository.submitSurvey(
                SessionManager.getToken(getActivity()).toString(),
                userId, questionCode, answerCode
            )
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }

    fun apiSubmitCriticsSuggest(description: String) {
        if (InternetConnection.checkConnection(getActivity())){
            getLoading().postValue(true)
            var userId = 0;
            SessionManager.getUser(getActivity())?.id?.let { userId = it }
            val postRepository = Repository.create()
            postRepository.submitCriticsSuggest(
                SessionManager.getToken(getActivity()).toString(),
                userId, description)
                .enqueue(object : Callback<JsonObject> {
                    override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                        Log.v("ERROR", t.message!!)
                        getLoading().postValue(false)
                        getError().postValue(true)
                    }

                    override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                        getLoading().postValue(false)
                        getSubmitCriticsSuggest().postValue(response)
                        Log.v("RESPONSE", response.body().toString())
                    }
                })
        } else getActivity().let { Alert.noConnectionDialog(it) }
    }
}