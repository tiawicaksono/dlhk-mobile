package dlhk.go.idn.component;

import android.app.Activity;
import android.graphics.drawable.BitmapDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.EditText;
import android.widget.PopupWindow;
import android.widget.TextView;

import dlhk.go.idn.R;

public class ConfirmationDialog extends PopupWindow implements View.OnClickListener {

    public TextView tvMessage;
    public EditText etNote;
    public TextView buttonNo;
    public TextView buttonYes;

    public View container;
    public View contentView;//root view

    private Activity mActivity;
    private String mMessage;
    private int duration = 200;
    public static class Builder{

        //Required
        private Activity activity;
        private ConfirmationDialog.OnClickListener listener;
        private String message;
        public Builder(Activity activity, String message, ConfirmationDialog.OnClickListener listener){
            this.activity = activity;
            this.message = message;
            this.listener = listener;
        }

        public ConfirmationDialog build(){
            return new ConfirmationDialog(this);
        }

    }

    public ConfirmationDialog(ConfirmationDialog.Builder builder){
        this.mActivity = builder.activity;
        this.mMessage = builder.message;
        this.mListener = builder.listener;
        initView();
    }

    private ConfirmationDialog.OnClickListener mListener;

    private void initView() {

        contentView = LayoutInflater.from(mActivity).inflate(R.layout.popup_confirmation_dialog , null);
        buttonNo = contentView.findViewById(R.id.buttonNo);
        buttonYes = contentView.findViewById(R.id.buttonYes);
        tvMessage = contentView.findViewById(R.id.tvMessage);
        etNote = contentView.findViewById(R.id.etNote);
        container = contentView.findViewById(R.id.container_picker);

        buttonYes.setOnClickListener(this);
        buttonNo.setOnClickListener(this);
        contentView.setOnClickListener(this);

        setTouchable(true);
        setFocusable(true);
        setBackgroundDrawable(new BitmapDrawable());
        setAnimationStyle(R.style.popup_window_animation);
        setContentView(contentView);
        setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        setHeight(ViewGroup.LayoutParams.MATCH_PARENT);
        setText();
    }

    private void setText() {
        tvMessage.setText(mMessage);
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
        } else if (v == buttonNo) {
            if (null != mListener)
                mListener.onNoClick();
            dismissPopWin();
        }else if (v == buttonYes) {
            if (null != mListener)
                mListener.onYesClick(etNote.getText().toString());
            dismissPopWin();
        }
    }

    public interface OnClickListener {
        void onNoClick();
        void onYesClick(String note);
    }
}

