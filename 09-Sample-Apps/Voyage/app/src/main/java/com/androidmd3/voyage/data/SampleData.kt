package com.androidmd3.voyage.data

import com.androidmd3.voyage.data.model.ChecklistItem
import com.androidmd3.voyage.data.model.Destination
import com.androidmd3.voyage.data.model.ItineraryCategory
import com.androidmd3.voyage.data.model.ItineraryItem
import com.androidmd3.voyage.data.model.Trip
import com.androidmd3.voyage.data.model.TripDay
import java.time.LocalDate

/**
 * 内置示例数据。
 *
 * 日期相对「今天」生成，保证无论哪天打开，都能同时看到即将出发 / 进行中 / 已结束三种状态。
 */
object SampleData {

    val destinations: List<Destination> = listOf(
        Destination(
            id = "kyoto",
            name = "京都",
            region = "关西 · 日本",
            summary = "寺院、庭园与鸭川边的小巷，秋天是最好的季节。",
            tags = listOf("文化", "美食", "徒步"),
            bestSeason = "秋",
            rating = 4.8f,
            artSeed = 1,
        ),
        Destination(
            id = "lisbon",
            name = "里斯本",
            region = "里斯本区 · 葡萄牙",
            summary = "七丘之上的黄色电车，海风把瓷砖墙面吹得发亮。",
            tags = listOf("城市", "美食", "摄影"),
            bestSeason = "春",
            rating = 4.7f,
            artSeed = 2,
        ),
        Destination(
            id = "iceland",
            name = "冰岛南岸",
            region = "南岸 · 冰岛",
            summary = "瀑布、黑沙滩与冰川湖，一条公路串起整段荒原。",
            tags = listOf("自然", "自驾", "摄影"),
            bestSeason = "夏",
            rating = 4.9f,
            artSeed = 3,
        ),
        Destination(
            id = "chiangmai",
            name = "清迈",
            region = "清迈府 · 泰国",
            summary = "古城里的咖啡馆与周末夜市，适合把行程排得很松。",
            tags = listOf("城市", "美食", "慢生活"),
            bestSeason = "冬",
            rating = 4.6f,
            artSeed = 4,
        ),
        Destination(
            id = "newyork",
            name = "纽约",
            region = "纽约州 · 美国",
            summary = "从中央公园走到布鲁克林，城市本身就是一条路线。",
            tags = listOf("城市", "艺术", "购物"),
            bestSeason = "秋",
            rating = 4.5f,
            artSeed = 5,
        ),
        Destination(
            id = "dali",
            name = "大理",
            region = "云南 · 中国",
            summary = "苍山与洱海之间，骑行、晒太阳和看云就够一天。",
            tags = listOf("自然", "慢生活", "骑行"),
            bestSeason = "春",
            rating = 4.7f,
            artSeed = 6,
        ),
    )

    fun trips(today: LocalDate = LocalDate.now()): List<Trip> = listOf(
        kyotoTrip(today),
        lisbonTrip(today),
        icelandTrip(today),
        chiangMaiTrip(today),
    )

    private fun kyotoTrip(today: LocalDate): Trip {
        val start = today.plusDays(12)
        return Trip(
            id = "trip-kyoto",
            title = "京都赏枫五日",
            destinationId = "kyoto",
            startDate = start,
            endDate = start.plusDays(4),
            travelers = 2,
            notes = "枫叶季人多，清水寺尽量早上 8 点前到。岚山小火车需要提前订票。",
            days = listOf(
                day(
                    start,
                    item("k1", "08:00", "清水寺", ItineraryCategory.Sight, "从仁王门进，避开 10 点后的团队客"),
                    item("k2", "12:30", "祇园午餐", ItineraryCategory.Food, "汤豆腐定食，已收藏两家备选"),
                    item("k3", "15:00", "二年坂散步", ItineraryCategory.Sight),
                ),
                day(
                    start.plusDays(1),
                    item("k4", "09:00", "伏见稻荷大社", ItineraryCategory.Sight, "千本鸟居走到四辻即可折返"),
                    item("k5", "14:00", "宇治平等院", ItineraryCategory.Sight),
                    item("k6", "18:30", "鸭川晚餐", ItineraryCategory.Food),
                ),
                day(
                    start.plusDays(2),
                    item("k7", "07:30", "岚山竹林", ItineraryCategory.Sight, "早到才有空镜"),
                    item("k8", "10:30", "嵯峨野小火车", ItineraryCategory.Transport, "已订 10:30 上行"),
                    item("k9", "16:00", "金阁寺", ItineraryCategory.Sight),
                ),
                day(start.plusDays(3), item("k10", "10:00", "锦市场", ItineraryCategory.Food), item("k11", "14:00", "京都国立博物馆", ItineraryCategory.Sight)),
                day(start.plusDays(4), item("k12", "09:30", "退房 → 关西机场", ItineraryCategory.Transport, "预留 2 小时办托运")),
            ),
            checklist = checklist(
                "护照与签证",
                "JR Pass 兑换券",
                "岚山小火车票",
                "充电宝",
                "雨具",
                "现金 2 万日元",
            ),
        )
    }

    private fun lisbonTrip(today: LocalDate): Trip {
        val start = today.minusDays(1)
        return Trip(
            id = "trip-lisbon",
            title = "里斯本周末",
            destinationId = "lisbon",
            startDate = start,
            endDate = start.plusDays(2),
            travelers = 1,
            notes = "住在 Alfama，晚上去 Miradouro 看日落。电车 28 路白天很挤，可以改坐 12 路。",
            days = listOf(
                day(
                    start,
                    item("l1", "15:00", "入住 Alfama", ItineraryCategory.Stay, "房东 15:00 后交钥匙"),
                    item("l2", "17:30", "圣乔治城堡日落", ItineraryCategory.Sight),
                    item("l3", "20:00", "Time Out Market 晚餐", ItineraryCategory.Food),
                ),
                day(
                    start.plusDays(1),
                    item("l4", "09:00", "贝伦塔", ItineraryCategory.Sight, "提前网上买票"),
                    item("l5", "11:00", "热罗尼莫斯修道院", ItineraryCategory.Sight),
                    item("l6", "12:30", "贝伦蛋挞", ItineraryCategory.Food, "堂食排队，外带更快"),
                    item("l7", "16:00", "LX Factory", ItineraryCategory.Sight),
                ),
                day(
                    start.plusDays(2),
                    item("l8", "10:00", "跳蚤市场", ItineraryCategory.Sight, "只在周二周六开"),
                    item("l9", "14:00", "机场", ItineraryCategory.Transport),
                ),
            ),
            checklist = checklist("护照", "转换插头", "舒适的鞋", "防晒"),
        )
    }

    private fun icelandTrip(today: LocalDate): Trip {
        val start = today.minusDays(120)
        return Trip(
            id = "trip-iceland",
            title = "冰岛环岛七日",
            destinationId = "iceland",
            startDate = start,
            endDate = start.plusDays(6),
            travelers = 2,
            notes = "全程 1 号公路，雷克雅未克租车。风很大，车门注意别被吹坏。",
            days = listOf(
                day(start, item("i1", "11:00", "取车 → 黄金圈", ItineraryCategory.Transport), item("i2", "15:00", "黄金瀑布", ItineraryCategory.Sight)),
                day(start.plusDays(1), item("i3", "09:00", "塞里雅兰瀑布", ItineraryCategory.Sight), item("i4", "14:00", "斯科加瀑布", ItineraryCategory.Sight)),
                day(start.plusDays(2), item("i5", "10:00", "黑沙滩", ItineraryCategory.Sight, "远离浪线"), item("i6", "15:00", "维克镇", ItineraryCategory.Stay)),
                day(start.plusDays(3), item("i7", "09:30", "冰川湖", ItineraryCategory.Sight), item("i8", "13:00", "钻石沙滩", ItineraryCategory.Sight)),
                day(start.plusDays(4), item("i9", "10:00", "冰河湖游船", ItineraryCategory.Sight)),
                day(start.plusDays(5), item("i10", "09:00", "返回雷克雅未克", ItineraryCategory.Transport), item("i11", "19:00", "追极光", ItineraryCategory.Sight, "云量 30% 以下再出门")),
                day(start.plusDays(6), item("i12", "12:00", "还车 → 机场", ItineraryCategory.Transport)),
            ),
            checklist = checklist("驾照翻译件", "防风外套", "防水裤", "泳衣", "离线地图"),
            favorite = true,
        )
    }

    private fun chiangMaiTrip(today: LocalDate): Trip {
        val start = today.plusDays(45)
        return Trip(
            id = "trip-chiangmai",
            title = "清迈慢生活",
            destinationId = "chiangmai",
            startDate = start,
            endDate = start.plusDays(3),
            travelers = 1,
            notes = "不排满。每天只定一个主要目的地，剩下时间留给咖啡馆和夜市。",
            days = listOf(
                day(start, item("c1", "14:00", "入住古城", ItineraryCategory.Stay), item("c2", "18:00", "周日夜市", ItineraryCategory.Food, "只在周日")),
                day(start.plusDays(1), item("c3", "09:00", "素贴山双龙寺", ItineraryCategory.Sight), item("c4", "15:00", "宁曼路咖啡", ItineraryCategory.Food)),
                day(start.plusDays(2), item("c5", "10:00", "大象保护营", ItineraryCategory.Sight, "只选不骑乘的营地"), item("c6", "19:00", "河边晚餐", ItineraryCategory.Food)),
                day(start.plusDays(3), item("c7", "11:00", "机场", ItineraryCategory.Transport)),
            ),
            checklist = checklist("防晒", "驱蚊液", "轻便鞋", "现金"),
        )
    }

    private fun day(date: LocalDate, vararg items: ItineraryItem) = TripDay(date = date, items = items.toList())

    private fun item(
        id: String,
        time: String,
        title: String,
        category: ItineraryCategory,
        note: String = "",
        done: Boolean = false,
    ) = ItineraryItem(id = id, time = time, title = title, category = category, note = note, done = done)

    private fun checklist(vararg texts: String) = texts.mapIndexed { index, text ->
        ChecklistItem(id = "check-$index-$text", text = text)
    }
}
