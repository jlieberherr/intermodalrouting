package ch.ttools.parsers

import ch.ttools.datastructures.pt.OperatingDayPeriod
import ch.ttools.datastructures.pt.Operator
import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.TripType
import java.util.*
import kotlin.reflect.KClass


@Target(AnnotationTarget.PROPERTY)
annotation class CSVFile(val fileName: String, val type: KClass<out Any>)

@Target(AnnotationTarget.PROPERTY)
annotation class CSVColumn(val columnName: String, val orderIndex: Int)

fun formatToString(el: Any?): String {
    return when (el) {
        is Stop -> el.id
        is Operator -> el.id
        is OperatingDayPeriod -> el.id.toString()
        is TripType -> el.id.toString()
        is TimeZone -> el.id
        else -> el.toString()
    }
}


