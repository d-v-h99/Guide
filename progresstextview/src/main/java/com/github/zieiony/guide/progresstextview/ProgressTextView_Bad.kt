package com.github.zieiony.guide.progresstextview

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.AttributeSet
import android.widget.TextView
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator



// Giả sử progress = 0.5, phần bên trái 50% sẽ có màu nền A, chữ màu B, và phần còn lại 50% bên phải giữ nguyên.
class ProgressTextView_Bad : androidx.appcompat.widget.AppCompatTextView {

    private var _progressColor: ColorStateList = DEFAULT_PROGRESSCOLOR // Màu nền cho phần đã "progress".
    private var _progress: Float = 0.0f
    private var _progressTextColor: ColorStateList = DEFAULT_PROGRESSTEXTCOLOR//Màu chữ cho phần đã "progress".

    @JvmOverloads//Dùng để Kotlin sinh thêm các constructor overload nếu dùng từ Java.
    //Giúp bạn dùng ProgressTextView_Bad(context) hoặc ProgressTextView_Bad(context, attrs) từ Java mà không bị lỗi thiếu constructor.
    constructor(context: Context, attrs: AttributeSet? = null) : super(context, attrs) {
        // Nếu attrs != null, tức là bạn đang khởi tạo view từ XML → đi vào đọc các custom attribute từ attrs.
        attrs?.let {
            val a = getContext().obtainStyledAttributes(attrs, R.styleable.ProgressTextView_Bad) //òng này dùng để lấy tất cả thuộc tính bạn đã khai báo trong attrs.xml.

            progress = a.getFloat(R.styleable.ProgressTextView_Bad_guide_progress, 0.0f)
            progressColor = a.getColorStateList(R.styleable.ProgressTextView_Bad_guide_progressColor)
                ?: DEFAULT_PROGRESSCOLOR
            progressTextColor = a.getColorStateList(R.styleable.ProgressTextView_Bad_guide_progressTextColor)
                ?: DEFAULT_PROGRESSTEXTCOLOR

            a.recycle()//Bắt buộc phải gọi để giải phóng tài nguyên TypedArray. Nếu không sẽ gây rò rỉ bộ nhớ (memory leak).
        }
    }

    // no new accessibility events
    override fun getAccessibilityClassName(): CharSequence {//p hệ thống biết đây là một custom view tên là ProgressTextView_Bad, không phải chỉ là TextView thông thường.
        return ProgressTextView_Bad::class.java.name
    }

    var progressColor
        get() = _progressColor
        set(value) {
            _progressColor = value
            // call invalidate to apply changes
            invalidate()
        }

    fun setProgressColor(color: Int) {
        progressColor = ColorStateList.valueOf(color)
        invalidate()
    }

    var progress
        get() = _progress
        set(value) {
            _progress = value
            invalidate()
        }

    var progressTextColor
        get() = _progressTextColor
        set(value) {
            _progressTextColor = value
            invalidate()
        }

    override fun draw(canvas: Canvas) {
        // save current values
        val textColor = textColors
        val backgroundColor = background

        // set progress colors. This triggers invalidate
        setTextColor(progressTextColor)
        // gan mau cho vung process
        //ColorStateList cho phép bạn định nghĩa màu khác nhau tương ứng với các trạng thái như:
        //android:state_pressed
        //android:state_focused
        //android:state_enabled

        //drawableState là một mảng trạng thái của View, -> Nó mô tả View hiện tại đang ở trạng thái nào (enabled, focused, pressed…).
        background = ColorDrawable(progressColor.getColorForState(drawableState, progressColor.defaultColor))

        // draw half of the view using clipping Vẽ phần từ trái đến vùng progress
        var saveCount = canvas.save()
        //Lưu lại trạng thái hiện tại của canvas (toạ độ, clipping, transform, …).
        //Trả về một saveCount (ID), giúp sau này có thể quay lại trạng thái này bằng restoreToCount().
        //Nó giống như bạn đánh dấu một thời điểm để sau đó có thể quay lại y chang như ban đầu.
            canvas.clipRect(0.0f, 0.0f, progress * width, height.toFloat())/// cắt canvas
        //Thiết lập vùng cắt (clipping rectangle) — nghĩa là chỉ vùng này mới được phép vẽ lên.
        //Mọi phần ngoài vùng clipRect sẽ không vẽ được.
        super.draw(canvas) //// vẽ TextView bình thường nhưng chỉ hiện phần đã cắt
        canvas.restoreToCount(saveCount)//Quay lại trạng thái canvas trước khi gọi save().
//        Gỡ bỏ vùng clip, undo mọi transform, v.v.
//        Điều này là bắt buộc nếu bạn không muốn vùng clip cũ ảnh hưởng đến các lần vẽ sau.
        //Chỉ vẽ phần bên trái của View theo tỷ lệ progress. Phần này sẽ dùng màu nền & màu chữ của progress.

        // r Khôi phục lại màu chữ và background ban đầu
        setTextColor(textColor)
        background = backgroundColor

        // . Vẽ phần từ sau progress → hết view
        saveCount = canvas.save()
        canvas.clipRect(progress * width, 0.0f, width.toFloat(), height.toFloat())
        super.draw(canvas)
        canvas.restoreToCount(saveCount)
        //left: điểm bắt đầu theo trục X (chiều ngang, từ trái sang phải).
        //
        //top: điểm bắt đầu theo trục Y (chiều dọc, từ trên xuống dưới).
        //
        //right: điểm kết thúc trục X.
        //
        //bottom: điểm kết thúc trục Y.
        /* Ví dụ:

View có width = 1000px, height = 100px

progress = 0.6f → progress * width = 600f

=> Vùng được phép vẽ là:
left   = 0.0f            (bắt đầu từ mép trái)
top    = 0.0f            (mép trên)
right  = 600f            (60% chiều rộng)
bottom = 100f            (chiều cao đầy đủ)
Phần còn lại vẽ được phần từ 60% đến hết View.
*/
    }
    fun animateProgress(duration: Long = 2000L) {
        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = duration
        animator.interpolator = LinearInterpolator()
        animator.addUpdateListener { animation ->
            progress = animation.animatedValue as Float
        }
        animator.start()
    }
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        animateProgress(7000L)
    }



    companion object {
        val DEFAULT_PROGRESSCOLOR = ColorStateList.valueOf(Color.WHITE)
        val DEFAULT_PROGRESSTEXTCOLOR = ColorStateList.valueOf(Color.BLACK)
    }
}