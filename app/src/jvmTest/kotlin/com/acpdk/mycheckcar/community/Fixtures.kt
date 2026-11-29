package com.acpdk.mycheckcar.community

import com.acpdk.mycheckcar.car.Day
import com.acpdk.mycheckcar.car.Entry
import com.acpdk.mycheckcar.car.EntryId
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.ServiceType
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.car.VehicleId

val leon = Vehicle(VehicleId(1), "El León", "Seat", "Leon", 2016, "1234 ABC", Fuel.Diesel, "EUR", false)

fun fill(id: Long, day: Day, odometer: Long, litres: Long, cents: Long, full: Boolean = true, missed: Boolean = false) =
    Entry(EntryId(id), leon.id, EntryKind.Refuel, day, odometer, cents, null, "secret note", litres * 1000, full, missed)

fun service(id: Long, day: Day, odometer: Long?, cents: Long, type: ServiceType = ServiceType.OilChange) =
    Entry(EntryId(id), leon.id, EntryKind.Service, day, odometer, cents, type.id, "", null, true, false)

class FakeServer(var knowledge: String? = null) : CommunityApi {
    val batches = mutableListOf<String>()
    var status = CommunityApi.ACCEPTED
    var fetches = 0
    var lastEtag: String? = null

    override suspend fun report(json: String): Int {
        batches += json
        return status
    }

    override suspend fun knowledge(etag: String?): Fetched {
        fetches++
        lastEtag = etag
        val body = knowledge ?: return Fetched(CommunityApi.NOTHING_YET, null, null)
        return if (etag == "v1") Fetched(CommunityApi.NOT_MODIFIED, "v1", null) else Fetched(CommunityApi.OK, "v1", body)
    }

    fun reports(): List<Json.Obj> =
        batches.flatMap { (Json.parse(it) as Json.Obj).list("reports") }.filterIsInstance<Json.Obj>()
}

const val KNOWLEDGE = """
{"schema":1,"min_reports":10,
 "consumption":[
  {"level":"fuel","key":"diesel","quarter":0,"reports":900,"p10":4.4,"p50":5.6,"p90":7.2},
  {"level":"make","key":"diesel/seat","quarter":0,"reports":120,"p10":4.5,"p50":5.5,"p90":6.9},
  {"level":"model","key":"diesel/seat/leon","quarter":0,"reports":42,"p10":4.6,"p50":5.4,"p90":6.6},
  {"level":"model","key":"diesel/seat/leon","quarter":4,"reports":12,"p10":5.0,"p50":5.9,"p90":7.0}],
 "cost_per_km":[
  {"currency":"EUR","fuel":"diesel","age":"all","reports":300,"p25":0.12,"p50":0.17,"p75":0.24,"km":15000},
  {"currency":"EUR","fuel":"diesel","age":"8-12","reports":30,"p25":0.14,"p50":0.19,"p75":0.26,"km":14500}],
 "fuel_prices":[
  {"country":"ES","currency":"EUR","fuel":"diesel","month":"2026-10","reports":30,"p50":1.489},
  {"country":"ES","currency":"EUR","fuel":"diesel","month":"2026-11","reports":25,"p50":1.459}],
 "service_prices":[],"intervals":[]}
"""
