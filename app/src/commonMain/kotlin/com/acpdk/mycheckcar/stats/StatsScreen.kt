package com.acpdk.mycheckcar.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.acpdk.mycheckcar.car.EntryKind
import com.acpdk.mycheckcar.car.Fuel
import com.acpdk.mycheckcar.car.Numbers
import com.acpdk.mycheckcar.car.Point
import com.acpdk.mycheckcar.car.Summary
import com.acpdk.mycheckcar.car.Vehicle
import com.acpdk.mycheckcar.community.PeerGroup
import com.acpdk.mycheckcar.community.Peers
import com.acpdk.mycheckcar.garage.VehicleRoute
import com.acpdk.mycheckcar.messages.ProductMessages
import com.acpdk.mycheckcar.messages.productMessages
import com.acpdk.mycheckcar.ui.Formats
import com.acpdk.mycheckcar.ui.LineChart
import com.acpdk.mycheckcar.ui.VehiclePicker
import dev.acpdk.core.Load
import dev.acpdk.core.navigation.Navigator
import dev.acpdk.core.shell.LocalBrand
import dev.acpdk.core.shell.ViewFrame
import dev.acpdk.kit.BarChart
import dev.acpdk.kit.DkSpace
import dev.acpdk.kit.DkTheme
import dev.acpdk.kit.Empty
import dev.acpdk.kit.Group
import dev.acpdk.kit.Kpi
import dev.acpdk.kit.Loading
import dev.acpdk.kit.Panel
import dev.acpdk.kit.Seg
import dev.acpdk.kit.infoRow

@Composable
internal fun StatsScreen(model: StatsModel, navigator: Navigator) {
    val m = productMessages()
    val state by model.state.collectAsState()
    ViewFrame(StatsRoute) {
        when (val load = state) {
            Load.Loading -> Loading(modifier = Modifier.padding(DkSpace.s5))
            is Load.Failed -> throw load.error
            is Load.Ready ->
                when {
                    load.value.current == null ->
                        Empty(
                            m.logNoVehicleTitle,
                            m.logNoVehicleText,
                            brand = LocalBrand.current,
                            action = m.vehicleNew,
                            onAction = { navigator.open(VehicleRoute()) },
                        )
                    load.value.entries == 0 -> {
                        Column(Modifier.fillMaxSize().padding(DkSpace.s4)) {
                            VehiclePicker(load.value.vehicles, load.value.current, model::select)
                            Empty(m.statsEmptyTitle, m.statsEmptyText, brand = LocalBrand.current)
                        }
                    }
                    else -> StatsBody(load.value, m, model)
                }
        }
    }
}

@Composable
private fun StatsBody(state: StatsState, m: ProductMessages, model: StatsModel) {
    val vehicle = state.current ?: return
    val f = Formats(m, vehicle.units)
    val summary = state.summary
    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = MAX_WIDTH)
                .fillMaxWidth()
                .padding(start = DkSpace.s4, end = DkSpace.s4, top = DkSpace.s4, bottom = DkSpace.s8),
            Arrangement.spacedBy(DkSpace.s5),
        ) {
            VehiclePicker(state.vehicles, vehicle, model::select)
            SummaryPanel(state, vehicle, m, f)
            if (vehicle.work || summary.income > 0) WorkPanel(summary, vehicle, m, f)
            state.trends?.let { TrendPanels(it, vehicle, m, f, model) }
            state.peers?.let { PeersPanel(it, vehicle, m, f) }
            ByKind(summary, vehicle, m, f)
        }
    }
}

@Composable
private fun SummaryPanel(state: StatsState, vehicle: Vehicle, m: ProductMessages, f: Formats) {
    val summary = state.summary
    val electric = vehicle.fuel.electric
    val (main, last) = if (electric) summary.charging to summary.lastCharging else summary.consumption to summary.lastConsumption
    val energy: (String) -> String = if (electric) m::statsEnergyPerKm else m::statsFuelPerKm
    Panel {
        Column(Modifier.padding(DkSpace.s4), Arrangement.spacedBy(DkSpace.s4)) {
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s4)) {
                Kpi(
                    m.statsConsumption,
                    main?.let { f.consumption(it, electric) } ?: m.statsNone,
                    Modifier.weight(1f),
                    comparison =
                        last?.let { m.statsLast(f.consumption(it, electric)) } ?: m.statsConsumptionHint,
                )
                Kpi(
                    m.statsCostPerKm,
                    summary.costPerKm?.let { f.moneyPerKm(it, vehicle.currency) } ?: m.statsNone,
                    Modifier.weight(1f),
                    comparison = summary.fuelPerKm?.let { energy(f.moneyPerKm(it, vehicle.currency)) },
                )
            }
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s4)) {
                Kpi(
                    m.statsSpent,
                    f.money(summary.spent, vehicle.currency),
                    Modifier.weight(1f),
                    comparison = m.statsEntries(state.entries),
                )
                Kpi(m.statsDistance, summary.distance?.let(f::km) ?: m.statsNone, Modifier.weight(1f))
            }
            if (vehicle.fuel == Fuel.PlugInHybrid) ElectricKpi(summary, m, f)
        }
    }
}

@Composable
private fun ElectricKpi(summary: Summary, m: ProductMessages, f: Formats) =
    Kpi(
        m.statsElectric,
        summary.charging?.let { f.consumption(it, true) } ?: m.statsNone,
        comparison = summary.lastCharging?.let { m.statsLast(f.consumption(it, true)) } ?: m.statsChargingHint,
    )

@Composable
private fun WorkPanel(summary: Summary, vehicle: Vehicle, m: ProductMessages, f: Formats) {
    val distance = summary.distance?.takeIf { it > 0 }
    fun perKm(cents: Long) = distance?.let { f.moneyPerKm(cents.toDouble() / it, vehicle.currency) }
    Panel {
        Column(Modifier.padding(DkSpace.s4), Arrangement.spacedBy(DkSpace.s4)) {
            Text(m.statsWork, style = MaterialTheme.typography.titleSmall, color = DkTheme.colors.textMuted)
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s4)) {
                Kpi(m.statsIncome, f.money(summary.income, vehicle.currency), Modifier.weight(1f), comparison = perKm(summary.income))
                Kpi(
                    m.statsBalance,
                    f.money(summary.balance, vehicle.currency),
                    Modifier.weight(1f),
                    comparison = perKm(summary.balance),
                    good = summary.balance >= 0,
                )
            }
        }
    }
}

@Composable
private fun ByKind(summary: Summary, vehicle: Vehicle, m: ProductMessages, f: Formats) {
    Group(m.statsByKind) {
        EntryKind.entries.filterNot { it == EntryKind.Income }.forEach { kind ->
            val cents = summary.byKind[kind] ?: 0L
            val label = if (kind == EntryKind.Refuel && vehicle.fuel.electric) m.entryEnergyElectric else m.kind(kind)
            infoRow(label, small = share(cents, summary.spent, m)) {
                Text(f.money(cents, vehicle.currency), style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
            }
        }
    }
}

@Composable
private fun TrendPanels(trends: Trends, vehicle: Vehicle, m: ProductMessages, f: Formats, model: StatsModel) {
    Seg(
        listOf(Range.Half to m.statsRangeHalf, Range.Year to m.statsRangeYear, Range.Two to m.statsRangeTwo),
        trends.range,
        model::range,
        Modifier.fillMaxWidth(),
    )
    Panel {
        Column(Modifier.padding(DkSpace.s4), Arrangement.spacedBy(DkSpace.s3)) {
            Text(m.statsMonthly, style = MaterialTheme.typography.titleSmall, color = DkTheme.colors.textMuted)
            val short = trends.months.size > LABELS
            val step = if (trends.months.size > SPARSE) 2 else 1
            key(trends.range) {
                BarChart(
                    trends.months.map { it.cents / CENTS },
                    trends.months.mapIndexed { index, month ->
                        val name = f.month(month.monthIndex)
                        when {
                            (trends.months.lastIndex - index) % step != 0 -> ""
                            short -> name.take(1).uppercase()
                            else -> name
                        }
                    },
                    highlight = trends.months.lastIndex,
                    format = { f.money((it * CENTS).toLong(), vehicle.currency) },
                    description = m.statsMonthly,
                )
            }
        }
    }
    TrendPanel(m.statsConsumptionTrend, m.statsTrendEmpty, trends.consumption, f) { f.per100(it, vehicle.fuel.electric) }
    TrendPanel(m.statsPriceTrend, m.statsPriceEmpty, trends.prices, f) { f.perUnit(it / CENTS, vehicle.currency, vehicle.fuel.electric) }
}

@Composable
private fun TrendPanel(title: String, empty: String, points: List<Point>, f: Formats, value: (Double) -> String) {
    Panel {
        Column(Modifier.padding(DkSpace.s4), Arrangement.spacedBy(DkSpace.s3)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = DkTheme.colors.textMuted)
            if (points.size < 2) {
                Text(empty, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
            } else {
                LineChart(
                    points,
                    label = { "${f.date(it.day)} · ${value(it.value)}" },
                    description = title + ": " + points.joinToString { "${f.date(it.day)} ${value(it.value)}" },
                    average = points.map { it.value }.average(),
                    edge = { f.date(it.day) },
                )
            }
        }
    }
}

@Composable
private fun PeersPanel(peers: Peers, vehicle: Vehicle, m: ProductMessages, f: Formats) {
    Panel {
        Column(Modifier.padding(DkSpace.s4), Arrangement.spacedBy(DkSpace.s4)) {
            Text(m.statsCommunity, style = MaterialTheme.typography.titleSmall, color = DkTheme.colors.textMuted)
            if (peers.empty) {
                Text(m.statsCommunityEmpty, style = MaterialTheme.typography.bodyMedium, color = DkTheme.colors.text)
                return@Column
            }
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(DkSpace.s4)) {
                peers.consumption?.let { group ->
                    val s = group.spread
                    val range = m.communityRange(f.per100(s.low, vehicle.fuel.electric), f.per100(s.high, vehicle.fuel.electric))
                    Kpi(
                        m.statsCommunityConsumption,
                        f.per100(s.middle, vehicle.fuel.electric),
                        Modifier.weight(1f),
                        comparison = basis(group, vehicle, m) + " · " + range,
                    )
                }
                peers.costPerKm?.let { s ->
                    Kpi(
                        m.statsCommunityCost,
                        f.perKm(s.middle, vehicle.currency),
                        Modifier.weight(1f),
                        comparison = m.communityRange(f.perKm(s.low, vehicle.currency), f.perKm(s.high, vehicle.currency)),
                    )
                }
            }
            peers.fuelPrice?.let { price ->
                Kpi(
                    m.statsCommunityFuel,
                    f.perUnit(price.perUnit, vehicle.currency, vehicle.fuel.electric),
                    comparison = m.communityReports(price.reports),
                )
            }
        }
    }
}

private fun basis(group: PeerGroup, vehicle: Vehicle, m: ProductMessages): String =
    when (group.level) {
        "model" -> "${vehicle.make.trim()} ${vehicle.model.trim()}"
        "make" -> vehicle.make.trim()
        else -> m.fuel(vehicle.fuel)
    } + ", " + m.communityReports(group.spread.reports)

private fun share(part: Long, total: Long, m: ProductMessages): String? =
    if (total <= 0) null else "${Numbers.decimal(part * PERCENT / total.toDouble(), 0, m.decimal)} %"

private const val CENTS = 100f
private const val LABELS = 6
private const val SPARSE = 12
private const val PERCENT = 100.0
private val MAX_WIDTH = 720.dp
