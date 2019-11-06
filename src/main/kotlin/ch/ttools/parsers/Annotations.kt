package ch.ttools.parsers

import ch.ttools.datastructures.pt.*
import java.util.*
import kotlin.reflect.KClass
import kotlin.reflect.KProperty1
import kotlin.reflect.full.findAnnotation


@Target(AnnotationTarget.PROPERTY)
annotation class CSVFile(val fileName: String, val type: KClass<out Any>, val orderIndex: Int)

@Target(AnnotationTarget.PROPERTY)
annotation class CSVColumn(val columnName: String, val orderIndex: Int)

fun formatToString(el: Any?): String {
    return when (el) {
        is Stop -> el.id
        is Operator -> el.id
        is OperatingDayPeriod -> el.id.toString()
        is Trip -> el.id
        is TripType -> el.id.toString()
        is TimeZone -> el.id
        is List<*> -> el.joinToString(separator = "") { if (it is Boolean) if (it) "1" else "0" else throw IllegalStateException("not implemented yet for type ${it!!::class.qualifiedName}") }
        else -> el.toString()
    }
}

fun getSortedHeaders(mProps: Collection<KProperty1<out Any, Any?>>): Array<String?> {
    val elProps = mProps.filter { elProp ->
        elProp.findAnnotation<CSVColumn>() != null
    }

    return elProps.sortedBy { elProp ->
        elProp.findAnnotation<CSVColumn>()?.orderIndex
    }.map { elProp ->
        elProp.findAnnotation<CSVColumn>()?.columnName
    }.toTypedArray()
}


