package com.example.tippy

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.vectordrawable.graphics.drawable.ArgbEvaluator

private const val TAG = "MainActivity"
private const val INITIAL_TIP_PERCENT = 15

class MainActivity : AppCompatActivity() {
    private lateinit var editTextBaseAmount: EditText
    private lateinit var seekBarTip: SeekBar
    private lateinit var textViewTipPercentLabel: TextView
    private lateinit var textViewTipAmount: TextView
    private lateinit var textViewTotalAmount: TextView
    private lateinit var textViewTipDescription: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        editTextBaseAmount = findViewById(R.id.editTextBaseAmount)
        seekBarTip = findViewById(R.id.seekBarTip)
        textViewTipPercentLabel = findViewById(R.id.textViewTipPercentLabel)
        textViewTipAmount = findViewById(R.id.textViewTipAmount)
        textViewTotalAmount = findViewById(R.id.textViewTotalAmount)
        textViewTipDescription = findViewById(R.id.textViewTipDescription)

        seekBarTip.progress = INITIAL_TIP_PERCENT
        textViewTipPercentLabel.text = "$INITIAL_TIP_PERCENT%"
        updateTipDescription(INITIAL_TIP_PERCENT)

        seekBarTip.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                Log.i(TAG, "OnProgressChanged $progress")
                textViewTipPercentLabel.text = "$progress%"
                computeTipAndTotal()
                updateTipDescription(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}

        })

        editTextBaseAmount.addTextChangedListener(object: TextWatcher{
            override fun afterTextChanged(s: Editable?) {
                Log.i(TAG, "AfterTextChanged $s")
                computeTipAndTotal()
            }

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {}

        })

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }

    private fun computeTipAndTotal() {
        if (editTextBaseAmount.text.isEmpty()){
            textViewTipAmount.text = ""
            textViewTotalAmount.text = ""
            return
        }
        // 1. Get the value of base and tip percent
        val baseAmount = editTextBaseAmount.text.toString().toDouble()
        val tipPercent = seekBarTip.progress

        // 2. Compute the tip and total
        val tipAmount = baseAmount * tipPercent / 100
        val totalAmount = baseAmount + tipAmount
        // 3. Update the UI
        textViewTipAmount.text = "%.2f".format(tipAmount)   //tipAmount.toString()
        textViewTotalAmount.text = "%.2f".format(totalAmount) // totalAmount.toString()
    }

    @SuppressLint("RestrictedApi")
    private fun updateTipDescription(tipPercent: Int) {
        val tipDecription = when (tipPercent){
            in 0..9 -> "Poor"
            in 10..14 -> "Acceptable"
            in 15..19 -> "Good"
            in 20..24 -> "Great"
            else -> "Amazing"
        }
        textViewTipDescription.text = tipDecription

        val color = ArgbEvaluator().evaluate(
            tipPercent.toFloat() / seekBarTip.max.toFloat(),
            ContextCompat.getColor(this, R.color.color_worst_tip),
            ContextCompat.getColor(this, R.color.color_best_tip)
        ) as Int
        textViewTipDescription.setTextColor(color)
    }

}