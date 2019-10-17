package ch.ttools

const val PATH_RESOURCES = "src/test/resources/"

// from https://github.com/google/transit/tree/master/gtfs/spec/en/examples
const val PATH_SAMPLE_GTFS_FEED = PATH_RESOURCES + "sample-feed-1.zip"

// from https://opentransportdata.swiss/de/dataset/timetable-2019-gtfs
// filtered with https://github.com/jlieberherr/jupyter-playground/blob/master/filter_gtfs.ipynb
// filtered routes ["1-85-j19-1", "61-265-Y-j19-1", "26-759-j19-1", "90-73-Y-j19-1", "6-1-j19-1"]
const val PATH_SAMPLE_GTFS_FEED_SMALL_CH = PATH_RESOURCES + "gtfsfp20192018-12-05_small.zip"

const val PATH_OUTPUT = "output"