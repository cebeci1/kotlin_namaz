package com.example.data.prayer

import com.example.data.model.PrayerTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.*

object PrayerCalculator {

    // Major Turkey cities defaults
    val TURKEY_CITIES = listOf(
        CityCoord("Adana", 37.0000, 35.3213, 3.0),
        CityCoord("Adıyaman", 37.7648, 38.2786, 3.0),
        CityCoord("Afyonkarahisar", 38.7507, 30.5567, 3.0),
        CityCoord("Ağrı", 39.7191, 43.0503, 3.0),
        CityCoord("Amasya", 40.6499, 35.8353, 3.0),
        CityCoord("Ankara", 39.9334, 32.8597, 3.0),
        CityCoord("Antalya", 36.8969, 30.7133, 3.0),
        CityCoord("Artvin", 41.1828, 41.8183, 3.0),
        CityCoord("Aydın", 37.8560, 27.8416, 3.0),
        CityCoord("Balıkesir", 39.6484, 27.8826, 3.0),
        CityCoord("Bartın", 41.6344, 32.3375, 3.0),
        CityCoord("Batman", 37.8812, 41.1351, 3.0),
        CityCoord("Bayburt", 40.2552, 40.2249, 3.0),
        CityCoord("Bilecik", 40.1419, 29.9793, 3.0),
        CityCoord("Bingöl", 38.8847, 40.4939, 3.0),
        CityCoord("Bitlis", 38.3938, 42.1232, 3.0),
        CityCoord("Bolu", 40.7350, 31.6080, 3.0),
        CityCoord("Burdur", 37.7203, 30.2908, 3.0),
        CityCoord("Bursa", 40.1815, 29.0610, 3.0),
        CityCoord("Çanakkale", 40.1553, 26.4142, 3.0),
        CityCoord("Çankırı", 40.6013, 33.6134, 3.0),
        CityCoord("Çorum", 40.5506, 34.9556, 3.0),
        CityCoord("Denizli", 37.7760, 29.0864, 3.0),
        CityCoord("Diyarbakır", 37.9144, 40.2306, 3.0),
        CityCoord("Düzce", 40.8438, 31.1565, 3.0),
        CityCoord("Edirne", 41.6818, 26.5623, 3.0),
        CityCoord("Elazığ", 38.6810, 39.2264, 3.0),
        CityCoord("Erzincan", 39.7500, 39.5000, 3.0),
        CityCoord("Erzurum", 39.9056, 41.2658, 3.0),
        CityCoord("Eskişehir", 39.7767, 30.5206, 3.0),
        CityCoord("Gaziantep", 37.0662, 37.3833, 3.0),
        CityCoord("Giresun", 40.9128, 38.3895, 3.0),
        CityCoord("Gümüşhane", 40.4600, 39.4814, 3.0),
        CityCoord("Hakkari", 37.5833, 43.7333, 3.0),
        CityCoord("Hatay", 36.2000, 36.1500, 3.0),
        CityCoord("Iğdır", 39.9194, 44.0436, 3.0),
        CityCoord("Isparta", 37.7648, 30.5566, 3.0),
        CityCoord("İstanbul", 41.0082, 28.9784, 3.0),
        CityCoord("İzmir", 38.4192, 27.1287, 3.0),
        CityCoord("Kahramanmaraş", 37.5858, 36.9371, 3.0),
        CityCoord("Karabük", 41.1984, 32.6227, 3.0),
        CityCoord("Karaman", 37.1759, 33.2287, 3.0),
        CityCoord("Kars", 40.6167, 43.1000, 3.0),
        CityCoord("Kastamonu", 41.3787, 33.7749, 3.0),
        CityCoord("Kayseri", 38.7312, 35.4787, 3.0),
        CityCoord("Kilis", 36.7184, 37.1212, 3.0),
        CityCoord("Kırıkkale", 39.8417, 33.5150, 3.0),
        CityCoord("Kırklareli", 41.7333, 27.2167, 3.0),
        CityCoord("Kırşehir", 39.1458, 34.1639, 3.0),
        CityCoord("Kocaeli", 40.8533, 29.8815, 3.0),
        CityCoord("Konya", 37.8714, 32.4846, 3.0),
        CityCoord("Kütahya", 39.4242, 29.9833, 3.0),
        CityCoord("Malatya", 38.3552, 38.3095, 3.0),
        CityCoord("Manisa", 38.6191, 27.4289, 3.0),
        CityCoord("Mardin", 37.3129, 40.7339, 3.0),
        CityCoord("Mersin", 36.8000, 34.6333, 3.0),
        CityCoord("Muğla", 37.2153, 28.3636, 3.0),
        CityCoord("Muş", 38.7432, 41.5064, 3.0),
        CityCoord("Nevşehir", 38.6244, 34.7144, 3.0),
        CityCoord("Niğde", 37.9667, 34.6793, 3.0),
        CityCoord("Ordu", 40.9833, 37.8833, 3.0),
        CityCoord("Osmaniye", 37.0743, 36.2467, 3.0),
        CityCoord("Rize", 41.0201, 40.5234, 3.0),
        CityCoord("Sakarya", 40.7569, 30.3783, 3.0),
        CityCoord("Samsun", 41.2928, 36.3313, 3.0),
        CityCoord("Şanlıurfa", 37.1591, 38.7969, 3.0),
        CityCoord("Siirt", 37.9333, 41.9500, 3.0),
        CityCoord("Sinop", 42.0264, 35.1622, 3.0),
        CityCoord("Sivas", 39.7477, 37.0179, 3.0),
        CityCoord("Şırnak", 37.5164, 42.4540, 3.0),
        CityCoord("Tekirdağ", 40.9833, 27.5167, 3.0),
        CityCoord("Tokat", 40.3167, 36.5500, 3.0),
        CityCoord("Trabzon", 41.0027, 39.7168, 3.0),
        CityCoord("Tunceli", 39.1079, 39.5401, 3.0),
        CityCoord("Uşak", 38.6823, 29.4082, 3.0),
        CityCoord("Van", 38.5000, 43.3730, 3.0),
        CityCoord("Yalova", 40.6551, 29.2769, 3.0),
        CityCoord("Yozgat", 39.8181, 34.8147, 3.0),
        CityCoord("Zonguldak", 41.4564, 31.7987, 3.0)
    )

    data class CityCoord(val name: String, val lat: Double, val lng: Double, val timezone: Double)

    fun calculateForDate(city: String, date: Calendar): PrayerTime {
        val cityObj = TURKEY_CITIES.find { it.name.lowercase() == city.lowercase() }
            ?: CityCoord("Ankara", 39.9334, 32.8597, 3.0)

        val year = date.get(Calendar.YEAR)
        val month = date.get(Calendar.MONTH) + 1
        val day = date.get(Calendar.DAY_OF_MONTH)
        
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dateIso = sdf.format(date.time)

        // Light astronomical calculation:
        // 1. Calculate Julian date
        val jd = getJulianDate(year, month, day)
        
        // 2. Solar Declination and Equation of Time
        val d = jd - 2451545.0
        val g = (357.529 + 0.98560028 * d) % 360.0
        val q = (280.459 + 0.98564736 * d) % 360.0
        val l = (q + 1.915 * sin(g.toRadians()) + 0.020 * sin((2.0 * g).toRadians())) % 360.0
        
        val r = 1.00014 - 0.01671 * cos(g.toRadians()) - 0.00014 * cos((2.0 * g).toRadians())
        val e = 23.439 - 0.00000036 * d
        
        val declination = asin(sin(e.toRadians()) * sin(l.toRadians())).toDegrees()
        
        val ra = (atan2(cos(e.toRadians()) * sin(l.toRadians()), cos(l.toRadians())).toDegrees() / 15.0 + 24.0) % 24.0
        val eqOfTime = q / 15.0 - ra
        
        // 3. Calculation of Dhuhr (Midday)
        var dhuhrDecimal = 12.0 + cityObj.timezone - (cityObj.lng / 15.0) - eqOfTime
        if (dhuhrDecimal < 0) dhuhrDecimal += 24.0
        if (dhuhrDecimal >= 24) dhuhrDecimal -= 24.0

        // 4. Sunrise & Sunset
        val sunriseHourAngle = calculateHourAngle(cityObj.lat, declination, -0.8333)
        val sunsetHourAngle = calculateHourAngle(cityObj.lat, declination, -0.8333)
        
        val sunriseDecimal = dhuhrDecimal - (sunriseHourAngle / 15.0)
        val sunsetDecimal = dhuhrDecimal + (sunsetHourAngle / 15.0)
        
        // 5. Fajr & Isha (using Turkey Diyanet standard angles: Fajr = -18 deg, Isha = -17 deg)
        val fajrHourAngle = calculateHourAngle(cityObj.lat, declination, -18.0)
        val ishaHourAngle = calculateHourAngle(cityObj.lat, declination, -17.0)

        val fajrDecimal = dhuhrDecimal - (fajrHourAngle / 15.0)
        val ishaDecimal = dhuhrDecimal + (ishaHourAngle / 15.0)

        // 6. Asr (Standard Diyanet 1x shadow factor)
        val asrShadowFactor = 1.0
        val asrHourAngle = calculateAsrAngle(cityObj.lat, declination, asrShadowFactor)
        val asrDecimal = dhuhrDecimal + (asrHourAngle / 15.0)

        // Apply fine-tuned Turkey Diyanet calibration offsets (in hours) to match the official calendar times:
        val fajrDecimalCalibrated = fajrDecimal + (3.0 / 60.0)
        val sunriseDecimalCalibrated = sunriseDecimal - (4.0 / 60.0)
        val dhuhrDecimalCalibrated = dhuhrDecimal + (6.0 / 60.0)
        val asrDecimalCalibrated = asrDecimal + (6.0 / 60.0)
        val sunsetDecimalCalibrated = sunsetDecimal + (7.0 / 60.0)
        val ishaDecimalCalibrated = ishaDecimal + (7.0 / 60.0)

        return PrayerTime(
            dateIso = dateIso,
            city = cityObj.name,
            fajr = formatPrayerTime(fajrDecimalCalibrated),
            sunrise = formatPrayerTime(sunriseDecimalCalibrated),
            dhuhr = formatPrayerTime(dhuhrDecimalCalibrated),
            asr = formatPrayerTime(asrDecimalCalibrated),
            maghrib = formatPrayerTime(sunsetDecimalCalibrated),
            isha = formatPrayerTime(ishaDecimalCalibrated)
        )
    }

    private fun getJulianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun calculateHourAngle(lat: Double, dec: Double, alt: Double): Double {
        val latRad = lat.toRadians()
        val decRad = dec.toRadians()
        val altRad = alt.toRadians()
        val cosH = (sin(altRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        if (cosH > 1.0) return 0.0 // never rises or set
        if (cosH < -1.0) return 180.0
        return acos(cosH).toDegrees()
    }

    private fun calculateAsrAngle(lat: Double, dec: Double, factor: Double): Double {
        val latRad = lat.toRadians()
        val decRad = dec.toRadians()
        val diff = abs(lat - dec).toRadians()
        val cotAngle = factor + tan(diff)
        val angleRad = atan(1.0 / cotAngle)
        val cosH = (sin(angleRad) - sin(latRad) * sin(decRad)) / (cos(latRad) * cos(decRad))
        if (cosH > 1.0) return 0.0
        if (cosH < -1.0) return 180.0
        return acos(cosH).toDegrees()
    }

    private fun formatPrayerTime(decimalTime: Double): String {
        var time = decimalTime
        if (time.isNaN()) return "00:00"
        
        // Wrap to 24 Hour clock
        time = (time + 24.0) % 24.0
        val hr = floor(time).toInt()
        val min = floor((time - hr) * 60.0).toInt()
        
        return String.format(Locale.US, "%02d:%02d", hr, min)
    }

    private fun Double.toRadians(): Double = Math.toRadians(this)
    private fun Double.toDegrees(): Double = Math.toDegrees(this)
}
