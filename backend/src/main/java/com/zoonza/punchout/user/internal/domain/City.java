package com.zoonza.punchout.user.internal.domain;

import jakarta.persistence.EnumeratedValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum City {
	BIRMINGHAM_AL("birmingham_al"),
	HUNTSVILLE_AL("huntsville_al"),
	ANCHORAGE_AK("anchorage_ak"),
	PHOENIX_AZ("phoenix_az"),
	TUCSON_AZ("tucson_az"),
	LITTLE_ROCK_AR("little_rock_ar"),
	LOS_ANGELES_CA("los_angeles_ca"),
	SAN_DIEGO_CA("san_diego_ca"),
	SAN_JOSE_CA("san_jose_ca"),
	SAN_FRANCISCO_CA("san_francisco_ca"),
	OAKLAND_CA("oakland_ca"),
	SACRAMENTO_CA("sacramento_ca"),
	FRESNO_CA("fresno_ca"),
	BAKERSFIELD_CA("bakersfield_ca"),
	RIVERSIDE_CA("riverside_ca"),
	IRVINE_CA("irvine_ca"),
	DENVER_CO("denver_co"),
	COLORADO_SPRINGS_CO("colorado_springs_co"),
	BOULDER_CO("boulder_co"),
	HARTFORD_CT("hartford_ct"),
	STAMFORD_CT("stamford_ct"),
	WILMINGTON_DE("wilmington_de"),
	WASHINGTON_DC("washington_dc"),
	MIAMI_FL("miami_fl"),
	FORT_LAUDERDALE_FL("fort_lauderdale_fl"),
	TAMPA_FL("tampa_fl"),
	ORLANDO_FL("orlando_fl"),
	JACKSONVILLE_FL("jacksonville_fl"),
	TALLAHASSEE_FL("tallahassee_fl"),
	ATLANTA_GA("atlanta_ga"),
	SAVANNAH_GA("savannah_ga"),
	HONOLULU_HI("honolulu_hi"),
	BOISE_ID("boise_id"),
	CHICAGO_IL("chicago_il"),
	INDIANAPOLIS_IN("indianapolis_in"),
	DES_MOINES_IA("des_moines_ia"),
	WICHITA_KS("wichita_ks"),
	LOUISVILLE_KY("louisville_ky"),
	LEXINGTON_KY("lexington_ky"),
	NEW_ORLEANS_LA("new_orleans_la"),
	BATON_ROUGE_LA("baton_rouge_la"),
	PORTLAND_ME("portland_me"),
	BALTIMORE_MD("baltimore_md"),
	BOSTON_MA("boston_ma"),
	WORCESTER_MA("worcester_ma"),
	DETROIT_MI("detroit_mi"),
	GRAND_RAPIDS_MI("grand_rapids_mi"),
	ANN_ARBOR_MI("ann_arbor_mi"),
	MINNEAPOLIS_MN("minneapolis_mn"),
	JACKSON_MS("jackson_ms"),
	KANSAS_CITY_MO("kansas_city_mo"),
	ST_LOUIS_MO("st_louis_mo"),
	BILLINGS_MT("billings_mt"),
	OMAHA_NE("omaha_ne"),
	LINCOLN_NE("lincoln_ne"),
	LAS_VEGAS_NV("las_vegas_nv"),
	RENO_NV("reno_nv"),
	MANCHESTER_NH("manchester_nh"),
	NEWARK_NJ("newark_nj"),
	JERSEY_CITY_NJ("jersey_city_nj"),
	ALBUQUERQUE_NM("albuquerque_nm"),
	NEW_YORK_NY("new_york_ny"),
	BUFFALO_NY("buffalo_ny"),
	ROCHESTER_NY("rochester_ny"),
	ALBANY_NY("albany_ny"),
	CHARLOTTE_NC("charlotte_nc"),
	RALEIGH_NC("raleigh_nc"),
	DURHAM_NC("durham_nc"),
	GREENSBORO_NC("greensboro_nc"),
	FARGO_ND("fargo_nd"),
	COLUMBUS_OH("columbus_oh"),
	CLEVELAND_OH("cleveland_oh"),
	CINCINNATI_OH("cincinnati_oh"),
	DAYTON_OH("dayton_oh"),
	OKLAHOMA_CITY_OK("oklahoma_city_ok"),
	TULSA_OK("tulsa_ok"),
	PORTLAND_OR("portland_or"),
	EUGENE_OR("eugene_or"),
	PHILADELPHIA_PA("philadelphia_pa"),
	PITTSBURGH_PA("pittsburgh_pa"),
	PROVIDENCE_RI("providence_ri"),
	CHARLESTON_SC("charleston_sc"),
	COLUMBIA_SC("columbia_sc"),
	GREENVILLE_SC("greenville_sc"),
	SIOUX_FALLS_SD("sioux_falls_sd"),
	NASHVILLE_TN("nashville_tn"),
	MEMPHIS_TN("memphis_tn"),
	KNOXVILLE_TN("knoxville_tn"),
	CHATTANOOGA_TN("chattanooga_tn"),
	HOUSTON_TX("houston_tx"),
	SAN_ANTONIO_TX("san_antonio_tx"),
	DALLAS_TX("dallas_tx"),
	AUSTIN_TX("austin_tx"),
	FORT_WORTH_TX("fort_worth_tx"),
	EL_PASO_TX("el_paso_tx"),
	SALT_LAKE_CITY_UT("salt_lake_city_ut"),
	PROVO_UT("provo_ut"),
	BURLINGTON_VT("burlington_vt"),
	RICHMOND_VA("richmond_va"),
	VIRGINIA_BEACH_VA("virginia_beach_va"),
	ARLINGTON_VA("arlington_va"),
	SEATTLE_WA("seattle_wa"),
	SPOKANE_WA("spokane_wa"),
	TACOMA_WA("tacoma_wa"),
	CHARLESTON_WV("charleston_wv"),
	MILWAUKEE_WI("milwaukee_wi"),
	MADISON_WI("madison_wi"),
	CHEYENNE_WY("cheyenne_wy"),
	OTHER("other");

	@EnumeratedValue
	private final String code;

	public static City fromNullable(String code) {
		return code == null ? null : City.from(code);
	}

	private static City from(String code) {
		for (City city : values()) {
			if (city.code.equals(code)) {
				return city;
			}
		}

		throw new IllegalArgumentException("Unknown city code: " + code);
	}
}
