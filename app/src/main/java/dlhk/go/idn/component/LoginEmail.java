package dlhk.go.idn.component;

import android.app.Activity;
import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupWindow;
import android.widget.TextView;

import dlhk.go.idn.R;
import dlhk.go.idn.databinding.PopupLoginEmailBinding;
import dlhk.go.idn.models.Total;
import dlhk.go.idn.utils.ValidationUtils;

public class LoginEmail extends PopupWindow implements View.OnClickListener {
    public PopupLoginEmailBinding bind;
    public EditText etEmail;
    public EditText etPassword;
    public ImageButton close;
    public Button buttonLogin;
    public TextView buttonForgotPassword;
    public TextView buttonRegistration;
    public View container;
    public View contentView;//root view

    private Activity mActivity;
    private Context mContext;
    public static int duration = 500;
    public static class Builder{

        //Required
        private Activity activity;
        private LoginEmail.OnClickListener listener;
        private Total total;
        public Builder(Activity activity, LoginEmail.OnClickListener listener){
            this.activity = activity;
            this.listener = listener;
        }

        public LoginEmail build(){
            return new LoginEmail(this);
        }

    }

    public LoginEmail(LoginEmail.Builder builder){
        this.mActivity = builder.activity;
        this.mListener = builder.listener;
        initView();
    }

    private LoginEmail.OnClickListener mListener;

    private void initView() {

        contentView = LayoutInflater.from(mActivity).inflate(R.layout.popup_login_email , null);
        container = contentView.findViewById(R.id.container_picker);

        etEmail = contentView.findViewById(R.id.etEmail);
        etPassword = contentView.findViewById(R.id.etPassword);
        buttonLogin = contentView.findViewById(R.id.buttonLogin);
        buttonForgotPassword = contentView.findViewById(R.id.buttonForgotPassword);
        buttonRegistration = contentView.findViewById(R.id.buttonRegistration);
        close = contentView.findViewById(R.id.close);
        close.setOnClickListener(this);
        buttonLogin.setOnClickListener(this);
        buttonForgotPassword.setOnClickListener(this);
        buttonRegistration.setOnClickListener(this);
//        contentView.setOnClickListener(this);

        setTouchable(true);
        setFocusable(true);
        // setOutsideTouchable(true);
        setBackgroundDrawable(new BitmapDrawable());
        setAnimationStyle(R.style.popup_window_animation);
        setContentView(contentView);
        setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        setHeight(ViewGroup.LayoutParams.MATCH_PARENT);
    }



    /**
     * Show popWindow
     *
     * @param activity
     */
    public void showPopWin(Activity activity) {

        if (null != activity) {

            TranslateAnimation trans = new TranslateAnimation(
                    Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF,
                    0, Animation.RELATIVE_TO_SELF, 1,
                    Animation.RELATIVE_TO_SELF, 0);

            showAtLocation(activity.getWindow().getDecorView(), Gravity.BOTTOM,
                    0, 0);
            trans.setDuration(duration);
            trans.setInterpolator(new AccelerateDecelerateInterpolator());

            container.startAnimation(trans);
        }
    }

    /**
     * Dismiss popWindow
     */
    public void dismissPopWin() {

        TranslateAnimation trans = new TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, 0,
                Animation.RELATIVE_TO_SELF, 0, Animation.RELATIVE_TO_SELF, 1);

        trans.setDuration(duration);
        trans.setInterpolator(new AccelerateInterpolator());
        trans.setAnimationListener(new Animation.AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {

                dismiss();
            }
        });

        container.startAnimation(trans);
    }

    @Override
    public void onClick(View v) {

        if (v == contentView) {
            dismissPopWin();
        } else if (v == buttonLogin) {
            if (!etEmail.getText().toString().isEmpty()){
                if (ValidationUtils.Companion.isValidEmail(etEmail.getText().toString())){
                    if (!etPassword.getText().toString().isEmpty()){
                        if (etPassword.getText().toString().length() >= 6){
                            if (null != mListener)
                                mListener.onLoginEmail(etEmail.getText().toString(), etPassword.getText().toString());
                            dismissPopWin();
                        } else etPassword.setError(mActivity.getString(R.string.message_password_min_6_char));
                    } else etPassword.setError(mActivity.getString(R.string.message_password_is_empty));
                } else etEmail.setError(mActivity.getString(R.string.message_email_not_valid));
            } else etEmail.setError(mActivity.getString(R.string.message_email_is_empty));
        } else if (v == buttonForgotPassword) {
            if (null != mListener) mListener.onForgotPassword();
            dismissPopWin();
        } else if (v == buttonRegistration) {
            if (null != mListener) mListener.onRegistration();
            dismissPopWin();
        } else if (v == close) { dismissPopWin(); }
    }

    public interface OnClickListener {
        void onLoginEmail(String email, String password);
        void onForgotPassword();
        void onRegistration();
    }
}

