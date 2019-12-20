package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Timetable
import ch.ttools.routers.raptors.RaptorRoute
import java.time.LocalDate

class SimpleRaptorData(timetableInput: Timetable, date: LocalDate, nbDays: Int = 2) {
    init {
        val datePlusNbDays = date.plusDays(nbDays.toLong())
        val toDate = if (datePlusNbDays <= timetableInput.metaData.endDate) datePlusNbDays else timetableInput.metaData.endDate
        val timetable = timetableInput.filterToDatePeriod(date, toDate)
        timetable.tripPerId.values.groupBy { RaptorRoute(it.stops) }
        // TODO("consider that two trips can only be in the same route if one does not overtake the other")
    }
}
