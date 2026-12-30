package com.rizqi.guestlog.repositori

import android.content.Context
import com.rizqi.guestlog.modeldata.IndonesiaRegions
import com.rizqi.guestlog.modeldata.RegionItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

interface RegionRepository {
    suspend fun getIndonesiaRegions(): IndonesiaRegions
    suspend fun getVillages(districtCode: String): List<RegionItem>
}

class AssetRegionRepository(
    private val appContext: Context
) : RegionRepository {

    @Volatile
    private var cached: IndonesiaRegions? = null
    private val villagesCache = ConcurrentHashMap<String, List<RegionItem>>()

    override suspend fun getIndonesiaRegions(): IndonesiaRegions {
        cached?.let { return it }
        return withContext(Dispatchers.IO) {
            cached?.let { return@withContext it }

            val provinces = mutableListOf<RegionItem>()
            val regencies = mutableMapOf<String, MutableList<RegionItem>>()
            val districts = mutableMapOf<String, MutableList<RegionItem>>()

            appContext.assets.open("wilayah_indonesia.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                for (rawLine in lines) {
                    val line = rawLine.trim()
                    if (line.isEmpty()) continue
                    val tabIndex = line.indexOf('\t')
                    if (tabIndex <= 0) continue
                    val code = line.substring(0, tabIndex).trim()
                    val name = line.substring(tabIndex + 1).trim()
                    val item = RegionItem(code = code, name = name)
                    when (code.length) {
                        2 -> provinces.add(item)
                        5 -> regencies.getOrPut(code.substring(0, 2)) { mutableListOf() }.add(item)
                        8 -> districts.getOrPut(code.substring(0, 5)) { mutableListOf() }.add(item)
                    }
                }
            }

            val result = IndonesiaRegions(
                provinces = provinces.sortedBy { it.name.lowercase() },
                regenciesByProvince = regencies.mapValues { (_, list) ->
                    list.sortedBy { it.name.lowercase() }
                },
                districtsByRegency = districts.mapValues { (_, list) ->
                    list.sortedBy { it.name.lowercase() }
                }
            )
            cached = result
            result
        }
    }

    override suspend fun getVillages(districtCode: String): List<RegionItem> {
        villagesCache[districtCode]?.let { return it }
        return withContext(Dispatchers.IO) {
            villagesCache[districtCode]?.let { return@withContext it }

            val prefix = "$districtCode."
            val matched = mutableListOf<RegionItem>()
            var seenPrefix = false

            appContext.assets.open("wilayah_kelurahan.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
                for (rawLine in lines) {
                    if (rawLine.isEmpty()) continue
                    if (rawLine.startsWith(prefix)) {
                        seenPrefix = true
                        val tabIndex = rawLine.indexOf('\t')
                        if (tabIndex > 0) {
                            matched.add(
                                RegionItem(
                                    code = rawLine.substring(0, tabIndex).trim(),
                                    name = rawLine.substring(tabIndex + 1).trim()
                                )
                            )
                        }
                    } else if (seenPrefix) {
                        break
                    }
                }
            }

            val sorted = matched.sortedBy { it.name.lowercase() }
            villagesCache[districtCode] = sorted
            sorted
        }
    }
}
