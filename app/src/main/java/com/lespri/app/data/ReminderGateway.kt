package com.lespri.app.data

interface ReminderGateway {
    fun rescheduleForJadwal(jadwal: Jadwal, exceptions: List<PengecualianSesi>)
    fun cancelForJadwal(jadwalId: String)
    fun reconcileAll(jadwalList: List<Jadwal>, exceptions: List<PengecualianSesi>)
    fun cancelAll()
}
