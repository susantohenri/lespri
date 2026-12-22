package com.lespri.app.data

interface ReminderGateway {
    fun rescheduleForJadwal(jadwal: Jadwal)
    fun cancelForJadwal(jadwalId: String)
    fun reconcileAll(jadwalList: List<Jadwal>)
    fun cancelAll()
}
