package com.example.currencyconverter

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    // Khai báo các biến cho các thành phần UI
    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editTextAmountFrom: EditText
    private lateinit var editTextAmountTo: EditText

    // Biến cờ để kiểm soát việc cập nhật, tránh gây ra vòng lặp vô hạn
    private var isUpdating = false

    // Danh sách các loại tiền tệ
    private val currencies = listOf(
        "USD", "EUR", "JPY", "GBP", "AUD",
        "CAD", "CHF", "CNY", "HKD", "NZD", "VND"
    )

    // Tỷ giá hối đoái cố định so với USD (USD được coi là 1.0)
    private val exchangeRates = mapOf(
        "USD" to 1.0,        // Đô la Mỹ
        "EUR" to 0.92,       // Euro
        "JPY" to 157.44,     // Yên Nhật
        "GBP" to 0.79,       // Bảng Anh
        "AUD" to 1.50,       // Đô la Úc
        "CAD" to 1.37,       // Đô la Canada
        "CHF" to 0.90,       // Franc Thụy Sĩ
        "CNY" to 7.25,       // Nhân dân tệ Trung Quốc
        "HKD" to 7.81,       // Đô la Hồng Kông
        "NZD" to 1.63,       // Đô la New Zealand
        "VND" to 25455.00    // Việt Nam Đồng
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ánh xạ các view từ file layout XML
        spinnerFrom = findViewById(R.id.spinnerFrom)
        spinnerTo = findViewById(R.id.spinnerTo)
        editTextAmountFrom = findViewById(R.id.editTextAmountFrom)
        editTextAmountTo = findViewById(R.id.editTextAmountTo)

        // Thiết lập Adapter để đổ danh sách tiền tệ vào Spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        // Đặt giá trị mặc định cho Spinner khi ứng dụng khởi động
        spinnerFrom.setSelection(currencies.indexOf("VND"))
        spinnerTo.setSelection(currencies.indexOf("USD"))

        // Thêm trình lắng nghe sự kiện thay đổi văn bản cho EditText "From"
        editTextAmountFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Chỉ gọi hàm chuyển đổi nếu không phải là một sự kiện cập nhật tự động
                if (!isUpdating) {
                    convertCurrency(fromEditText = editTextAmountFrom, toEditText = editTextAmountTo)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Thêm trình lắng nghe sự kiện thay đổi văn bản cho EditText "To"
        editTextAmountTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // Chỉ gọi hàm chuyển đổi nếu không phải là một sự kiện cập nhật tự động
                if (!isUpdating) {
                    convertCurrency(fromEditText = editTextAmountTo, toEditText = editTextAmountFrom)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Tạo trình lắng nghe sự kiện chọn item cho cả hai Spinner
        val selectionListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Khi người dùng thay đổi lựa chọn tiền tệ, thực hiện chuyển đổi lại
                // Ưu tiên chuyển đổi từ ô "From"
                convertCurrency(fromEditText = editTextAmountFrom, toEditText = editTextAmountTo)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerFrom.onItemSelectedListener = selectionListener
        spinnerTo.onItemSelectedListener = selectionListener
    }

    /**
     * Hàm thực hiện việc chuyển đổi tiền tệ
     * @param fromEditText EditText chứa số tiền nguồn
     * @param toEditText EditText sẽ hiển thị kết quả
     */
    private fun convertCurrency(fromEditText: EditText, toEditText: EditText) {
        // Đặt cờ isUpdating thành true để ngăn chặn việc gọi lại hàm này một cách lặp lại
        isUpdating = true

        // Xác định chiều chuyển đổi dựa trên EditText nào được truyền vào
        val fromSpinner: Spinner
        val toSpinner: Spinner

        if (fromEditText.id == R.id.editTextAmountFrom) {
            fromSpinner = spinnerFrom
            toSpinner = spinnerTo
        } else {
            fromSpinner = spinnerTo
            toSpinner = spinnerFrom
        }

        val fromCurrency = fromSpinner.selectedItem.toString()
        val toCurrency = toSpinner.selectedItem.toString()

        val amountText = fromEditText.text.toString()

        if (amountText.isNotEmpty()) {
            try {
                val amount = amountText.toDouble()
                val rateFrom = exchangeRates[fromCurrency] ?: 1.0 // Mặc định là 1.0 nếu không tìm thấy
                val rateTo = exchangeRates[toCurrency] ?: 1.0

                // Công thức chuyển đổi:
                // 1. Chuyển đổi số tiền nguồn về đơn vị cơ sở (USD)
                val amountInUSD = amount / rateFrom
                // 2. Chuyển đổi từ USD sang đơn vị tiền tệ đích
                val result = amountInUSD * rateTo

                // Định dạng kết quả với 2 chữ số thập phân và hiển thị lên toEditText
                toEditText.setText(String.format("%.2f", result))
            } catch (e: NumberFormatException) {
                // Nếu người dùng nhập không phải là số, xóa kết quả
                toEditText.setText("")
            }
        } else {
            // Nếu ô nhập trống, ô kết quả cũng trống
            toEditText.setText("")
        }

        // Đặt lại cờ isUpdating sau khi hoàn tất cập nhật
        isUpdating = false
    }
}