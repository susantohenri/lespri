package com.lespri.app.data

interface ReminderGateway {
    fun rescheduleForJadwal(jadwal: Jadwal, exceptions: List<PengecualianSesi>)
    fun cancelForJadwal(jadwalId: String)
    fun reconcileAll(jadwalList: List<Jadwal>, exceptions: List<PengecualianSesi>)
    fun scheduleCutiReturn(muridId: String, tanggalKembali: String, namaMurid: String)
    fun cancelCutiReturn(muridId: String)
    fun reconcileCuti(muridList: List<Murid>)
    fun cancelAll()
}
