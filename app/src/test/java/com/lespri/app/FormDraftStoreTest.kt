package com.lespri.app

import com.lespri.app.ui.FormDraftStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormDraftStoreTest {
    @Test
    fun pendingOnlySavedOnCommit() {
        val store = FormDraftStore()
        var value = "awal"
        store.putPending("form:a:nama") { value }

        value = "baru"
        assertNull(store.get("form:a:nama"))

        store.commit()
        assertEquals("baru", store.get("form:a:nama"))
    }

    @Test
    fun draftsAreIsolatedPerKeyAndCanBeCleared() {
        val store = FormDraftStore()
        store.putPending("murid_form:new:nama") { "Ani" }
        store.putPending("murid_form:m1:nama") { "Budi" }
        store.commit()

        assertEquals("Ani", store.get("murid_form:new:nama"))
        assertEquals("Budi", store.get("murid_form:m1:nama"))

        store.clearPrefix("murid_form:new:")
        assertNull(store.get("murid_form:new:nama"))
        assertEquals("Budi", store.get("murid_form:m1:nama"))
    }

    @Test
    fun disposedFormIsNotCommitted() {
        val store = FormDraftStore()
        store.putPending("form:a:nama") { "sementara" }
        store.removePending("form:a:nama")
        store.commit()
        assertNull(store.get("form:a:nama"))
    }

    @Test
    fun nullValueCanBeStored() {
        val store = FormDraftStore()
        store.putPending("form:a:selectedMurid") { null }
        store.commit()
        assertNull(store.get("form:a:selectedMurid"))
    }
}
