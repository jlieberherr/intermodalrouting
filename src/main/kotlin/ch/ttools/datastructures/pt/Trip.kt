package ch.ttools.datastructures.pt

open class Section(val fromStop: Stop, val toStop: Stop)

class TripSection(fromStop: Stop, toStop: Stop, val dep: Int, val arr: Int) : Section(fromStop, toStop)

class Trip(tripSections: List<TripSection>)
