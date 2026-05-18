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
import android.widget.PopupWindow;
import android.widget.TextView;

import dlhk.go.idn.R;
import dlhk.go.idn.databinding.PopupLoginEmailBinding;

public class UpdateApps extends PopupWindow implements View.OnClickListener {
    public PopupLoginEmailBinding bind;
    public TextView buttonIgnore;
    public TextView buttonUpdateNow;
    public TextView tvWhatsNew;
    public View container;
    public View contentView;//root view

    private Activity mActivity;
    private String mWhatsNew;
    public static int duration = 500;
    public static class Builder{

        //Required
        private Activity activity;
        private UpdateApps.OnClickListener listener;
        private String whatsNew;
        public Builder(Activity activity, String whatsNew, UpdateApps.OnClickListener listener){
            this.activity = activity;
            this.whatsNew = whatsNew;
            this.listener = listener;
        }

        public UpdateApps build(){
            return new UpdateApps(this);
        }

    }

    public UpdateApps(UpdateApps.Builder builder){
        this.mActivity = builder.activity;
        this.mListener = builder.listener;
        this.mWhatsNew = builder.whatsNew;
        initView();
    }

    private UpdateApps.OnClickListener mListener;

    private void initView() {

        contentView = LayoutInflater.from(mActivity).inflate(R.layout.popup_update_apps , null);
        container = contentView.findViewById(R.id.container_picker);

        buttonIgnore = contentView.findViewById(R.id.button_ignore);
        buttonUpdateNow = contentView.findViewById(R.id.button_update_now);
        tvWhatsNew = contentView.findViewById(R.id.tvWhatsNew);
        buttonIgnore.setOnClickListener(this);
        buttonUpdateNow.setOnClickListener(this);

        setTvWhatsNew();
        setTouchable(true);
        setBackgroundDrawable(new BitmapDrawable());
        setAnimationStyle(R.style.popup_window_animation);
        setContentView(contentView);
        setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        setHeight(ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private void setTvWhatsNew() {
        tvWhatsNew.setText(mWhatsNew);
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
        if (v == buttonIgnore) {
            if (null != mListener) mListener.onIgnore();
            dismissPopWin();
        } else if (v == buttonUpdateNow) {
            if (null != mListener) mListener.onUpdateNow();
            dismissPopWin();
        }
    }

    public interface OnClickListener {
        void onIgnore();
        void onUpdateNow();
    }
}

