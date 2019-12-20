package ch.ttools.routers.raptors.simple

import ch.ttools.datastructures.pt.Timetable
import java.time.LocalDate

class SimpleRaptorData(val timetable: Timetable, val date: LocalDate, val nbDays: Int = 2)