package ch.ttools.parsers

import ch.ttools.datastructures.pt.OperatingDayPeriod
import ch.ttools.datastructures.pt.Operator
import ch.ttools.datastructures.pt.Stop
import ch.ttools.datastructures.pt.TripType

interface RowSerializer<T> {
    fun toCsvRow(element: T): Array<String>
    fun fromCsvRow(row: Array<String>): T
}


@Target(AnnotationTarget.PROPERTY)
annotation class CSVFile(val fileName: String)

@Target(AnnotationTarget.PROPERTY)
annotation class CSVColumn(val columnName: String)

fun formatToString(el: Any?): String {
    return when (el) {
        is Stop -> el.id
        is Operator -> el.id
        is OperatingDayPeriod -> el.id.toString()
        is TripType -> el.id.toString()
        else -> el.toString()
    }
}


