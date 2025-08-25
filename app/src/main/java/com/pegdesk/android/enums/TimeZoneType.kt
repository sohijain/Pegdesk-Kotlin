package com.pegdesk.android.enums

enum class TimeZoneType(val code :String, val dayLightTimeCode:String,val zoneId:String, val useDST:Boolean = false) {

    PST("PST", "PDT","America/Los_Angeles"),
    CST("CST","CDT","America/Chicago",false),
    HST("HST","","US/Hawaii"),
    HST_Honolulu("HST","","Pacific/Honolulu"),
    CHST("CHST","CHST","Pacific/Guam", false),
    AKDT("AKDT","","US/Alaska"),
    Anchorage("AKST","AKDT","America/Anchorage"),
    Metlakatla("AKDT","","America/Metlakatla"),
    Nome("AKDT","","America/Nome"),
    Sitka("AKDT","","America/Sitka"),
    Yakutat("AKDT","","America/Yakutat",false),
    MST("MST","MDT","US/Arizona"),
    MAT("MST","MST","America/Phoenix"),
    MDT("MST","MDT","America/Denver",false),
    Knox("CST", "","America/Indiana/Knox"),
    Tell_City("CST", "","America/Indiana/Tell_City"),
    Menominee("CST", "","America/Menominee"),
    Beulah("CST",  "","America/North_Dakota/Beulah",false),
    Center("CST", "","America/North_Dakota/Center"),
    New_Salem("CST", "","America/North_Dakota/New_Salem"),
    EST("EST", "","America/Detroit",false),
    Marengo("EST","","America/Indiana/Marengo" ),
    Petersburg("EST","","America/Indiana/Petersburg" ),
    Vevay("EST", "","America/Indiana/Vevay",false),
    Vincennes("EST","","America/Indiana/Vincennes" ),
    Winamac("EST",  "","America/Indiana/Winamac"),
    Louisville("EST","","America/Kentucky/Louisville" ),
    Monticello("EST", "","America/Kentucky/Monticello" ),
    AST("AST", "AST","America/Puerto_Rico" ),
    SST("SST", "SST","Pacific/Pago_Pago" ),
    New_York("EST","EDT","America/New_York",false );
    companion object {
        fun from(findValue: String): TimeZoneType = values().find { it.zoneId.equals(findValue )} ?: PST
    }
}