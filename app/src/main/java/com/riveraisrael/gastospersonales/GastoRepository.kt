package com.riveraisrael.gastospersonales

import com.riveraisrael.gastospersonales.dao.GastoDao
import kotlinx.coroutines.flow.Flow

// recibe datos desde GastoDao
class GastoRepository(private val gastoDao: GastoDao) {
    val gastos: Flow<List<Gasto>> = gastoDao.obtenerTodo()
    val totalPendientes: Flow<Double?> = gastoDao.totalPendiente()

    suspend fun insertar(gasto: Gasto) = gastoDao.insertar(gasto)
    suspend fun actualizar(gasto: Gasto) = gastoDao.actualizar(gasto)
    suspend fun eliminar(gasto: Gasto) = gastoDao.eliminar(gasto)
}