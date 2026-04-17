package com.example.biometricos.components

import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.biometricos.domain.model.WorkoutEntry
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import androidx.compose.material3.MaterialTheme

@Composable
fun WorkoutChart(workouts: List<WorkoutEntry>) {
    val colorPrimary = MaterialTheme.colorScheme.primary.toArgb()
    val colorOnSurface = MaterialTheme.colorScheme.onSurface.toArgb()

    AndroidView(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        factory = { context ->
            BarChart(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                description.isEnabled = false
                legend.isEnabled = false
                setDrawGridBackground(false)
                setTouchEnabled(true)
                
                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    textColor = colorOnSurface
                    granularity = 1f
                }
                
                axisLeft.apply {
                    setDrawGridLines(true)
                    textColor = colorOnSurface
                    axisMinimum = 0f
                }
                
                axisRight.isEnabled = false
            }
        },
        update = { chart ->
            val entries = workouts.takeLast(7).mapIndexed { index, workout ->
                BarEntry(index.toFloat(), workout.distanceKm.toFloat())
            }
            
            val dataSet = BarDataSet(entries, "Kilómetros").apply {
                color = colorPrimary
                valueTextColor = colorOnSurface
                valueTextSize = 10f
            }
            
            chart.data = BarData(dataSet)
            chart.invalidate()
        }
    )
}
