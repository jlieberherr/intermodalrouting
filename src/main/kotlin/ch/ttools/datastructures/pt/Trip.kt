package ch.ttools.datastructures.pt

class Trip(val id: String, val tripSections: List<TripSection>)

class TripSection(fromStop: Stop,
                  toStop: Stop,
                  val dep: Int,
                  val arr: Int,
                  val operatingDays: OperatingDayPeriod = OperatingDayPeriod.DEFAULT_OPERATING_DAY_PERIOD,
                  val boardingAllowed: Boolean = true,
                  val alightingAllowed: Boolean = true,
                  val operator: Operator = Operator.DEFAULT_OPERATOR)
    : Section(fromStop, toStop)

