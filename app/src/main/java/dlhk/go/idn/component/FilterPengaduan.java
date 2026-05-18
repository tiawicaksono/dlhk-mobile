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
import android.widget.RelativeLayout;
import android.widget.TextView;

import dlhk.go.idn.R;
import dlhk.go.idn.models.Total;
import dlhk.go.idn.utils.FontUtils;

public class FilterPengaduan extends PopupWindow implements View.OnClickListener {

    public static final String TYPE_SEMUA = "Z";
    public static final String TYPE_BARU = "A";
    public static final String TYPE_PROSES = "P";
    public static final String TYPE_SELESAI = "S";
    public RelativeLayout btnPengaduanSemua;
    public RelativeLayout btnPengaduanBaru;
    public RelativeLayout btnPengaduanProses;
    public RelativeLayout btnPengaduanSelesai;
    public TextView tvTitle;
    public TextView lblPengaduanSemua;
    public TextView lblPengaduanBaru;
    public TextView lblPengaduanProses;
    public TextView lblPengaduanSelesai;

    public View container;
    public View contentView;//root view

    private Activity mActivity;
    private Total mTotal;
    private int duration = 200;
    public static class Builder{

        //Required
        private Activity activity;
        private FilterPengaduan.OnClickListener listener;
        private Total total;
        public Builder(Activity activity, Total total, FilterPengaduan.OnClickListener listener){
            this.activity = activity;
            this.total = total;
            this.listener = listener;
        }

        public FilterPengaduan build(){
            return new FilterPengaduan(this);
        }

    }

    public FilterPengaduan(FilterPengaduan.Builder builder){
        this.mActivity = builder.activity;
        this.mTotal = builder.total;
        this.mListener = builder.listener;
        initView();
    }

    private FilterPengaduan.OnClickListener mListener;

    private void initView() {

        contentView = LayoutInflater.from(mActivity).inflate(R.layout.popup_filter_pengaduan , null);
        btnPengaduanSemua = contentView.findViewById(R.id.btnPengaduanSemua);
        btnPengaduanBaru = contentView.findViewById(R.id.btnPengaduanBaru);
        btnPengaduanProses = contentView.findViewById(R.id.btnPengaduanProses);
        btnPengaduanSelesai = contentView.findViewById(R.id.btnPengaduanSelesai);

        tvTitle = contentView.findViewById(R.id.tvTitle);
        lblPengaduanSemua = contentView.findViewById(R.id.lblPengaduanSemua);
        lblPengaduanBaru = contentView.findViewById(R.id.lblPengaduanBaru);
        lblPengaduanProses = contentView.findViewById(R.id.lblPengaduanProses);
        lblPengaduanSelesai = contentView.findViewById(R.id.lblPengaduanSelesai);

        container = contentView.findViewById(R.id.container_picker);

        btnPengaduanSemua.setOnClickListener(this);
        btnPengaduanBaru.setOnClickListener(this);
        btnPengaduanProses.setOnClickListener(this);
        btnPengaduanSelesai.setOnClickListener(this);
        contentView.setOnClickListener(this);

        setTouchable(true);
        setFocusable(true);
        // setOutsideTouchable(true);
        setBackgroundDrawable(new BitmapDrawable());
        setAnimationStyle(R.style.popup_window_animation);
        setContentView(contentView);
        setWidth(ViewGroup.LayoutParams.MATCH_PARENT);
        setHeight(ViewGroup.LayoutParams.MATCH_PARENT);
        setTyface();
        setText();
    }

    private void setText() {
        lblPengaduanBaru.setText(mActivity.getString(R.string.pengaduan_baru));
        if (mTotal.getBaru() > 0){
            lblPengaduanBaru.append(" ( ");
            lblPengaduanBaru.append(String.valueOf(mTotal.getBaru()));
            lblPengaduanBaru.append(" )");
        }

        lblPengaduanProses.setText(mActivity.getString(R.string.pengaduan_diproses));
        if (mTotal.getProses() > 0){
            lblPengaduanProses.append(" ( ");
            lblPengaduanProses.append(String.valueOf(mTotal.getProses()));
            lblPengaduanProses.append(" )");
        }

        lblPengaduanSelesai.setText(mActivity.getString(R.string.pengaduan_selesai));
        if (mTotal.getSelesai() > 0){
            lblPengaduanSelesai.append(" ( ");
            lblPengaduanSelesai.append(String.valueOf(mTotal.getSelesai()));
            lblPengaduanSelesai.append(" )");
        }
    }
    private void setTyface(){
        tvTitle.setTypeface(FontUtils.Companion.fontInterBold(mActivity));
        lblPengaduanSemua.setTypeface(FontUtils.Companion.fontInterMedium(mActivity));
        lblPengaduanBaru.setTypeface(FontUtils.Companion.fontInterMedium(mActivity));
        lblPengaduanProses.setTypeface(FontUtils.Companion.fontInterMedium(mActivity));
        lblPengaduanSelesai.setTypeface(FontUtils.Companion.fontInterMedium(mActivity));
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
        } else if (v == btnPengaduanSemua) {
            if (null != mListener)
                mListener.onClick("");
            dismissPopWin();
        }else if (v == btnPengaduanBaru) {
            if (null != mListener)
                mListener.onClick(TYPE_BARU);
            dismissPopWin();
        }
        else if (v == btnPengaduanProses) {
            if (null != mListener)
                mListener.onClick(TYPE_PROSES);
            dismissPopWin();
        }else if (v == btnPengaduanSelesai) {
            if (null != mListener)
                mListener.onClick(TYPE_SELESAI);
            dismissPopWin();
        }
    }

    public interface OnClickListener {
        void onClick(String type);
    }
}

