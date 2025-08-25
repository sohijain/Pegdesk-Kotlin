package com.pegdesk.android.enums

enum class SortOption(val key:String, val title:String, val buttonTitle:String) {
    id("id", "ID","ID"),
    dateCreatedBy("created_at","Date Created", "Date"),
    jobName("accountName","Job Name","Job"),
    form("inspectionForm","Form","Form"),
    score("score","Score","Score"),
    inspection("inspector","Inspector","Inspector"),
    region("region","Region","Region"),
    duration("duration","Duration","Duration"),
    qqv("qqv","QQV","QQV"),
    none("","None","Sort");
}