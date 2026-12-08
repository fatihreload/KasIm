package com.printerstruk.app.customer

import com.printerstruk.app.store.StoreType

import android.content.Context
import java.io.File

/** Menyimpan daftar pelanggan di memori HP (file customers.tsv di folder aplikasi). */
class CustomerStore(context: Context) {

    private val dir: File = context.filesDir
    private val file: File get() = StoreType.dataFile(dir, "customers.tsv")

    @Synchronized
    fun all(): List<Customer> = try {
        if (file.exists()) CustomerCodec.decode(file.readText()) else emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    @Synchronized
    fun save(customer: Customer): Customer {
        val (list, saved) = CustomerList.upsert(all(), customer)
        write(list)
        return saved
    }

    @Synchronized
    fun delete(id: Long) {
        write(CustomerList.remove(all(), id))
    }

    /** Ditulis ke file sementara dulu lalu diganti, agar data tidak rusak bila HP mati saat menyimpan. */
    private fun write(customers: List<Customer>) {
        val tmp = File(file.parentFile, "customers.tmp")
        tmp.writeText(CustomerCodec.encode(customers))
        if (!tmp.renameTo(file)) {
            file.writeText(CustomerCodec.encode(customers))
            tmp.delete()
        }
    }
}
