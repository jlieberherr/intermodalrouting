package ch.ttools

const val PATH_RESOURCES = "src/test/resources/"

const val PATH_RESOURCES_TT_GTFS = PATH_RESOURCES + "tt_gtfs/"
const val PATH_RESOURCES_TT_CSV = PATH_RESOURCES + "tt_csv/"

// from https://github.com/google/transit/tree/master/gtfs/spec/en/examples
const val PATH_SAMPLE_GTFS_FEED = PATH_RESOURCES_TT_GTFS + "sample-feed-1.zip"

// from https://opentransportdata.swiss/de/dataset/timetable-2019-gtfs
// filtered with https://github.com/jlieberherr/jupyter-playground/blob/master/filter_gtfs.ipynb
// filtered routes ["1-85-j19-1", "61-265-Y-j19-1", "26-759-j19-1", "90-73-Y-j19-1", "6-1-j19-1"]
const val PATH_SAMPLE_GTFS_FEED_SMALL_CH = PATH_RESOURCES_TT_GTFS + "gtfsfp20192018-12-05_small.zip"
// transformed to CSV-files
const val PATH_SAMPLE_CSV_SMALL_CH = PATH_RESOURCES_TT_CSV + "csv_20192018-12-05_small"

const val PATH_OUTPUT = "output"