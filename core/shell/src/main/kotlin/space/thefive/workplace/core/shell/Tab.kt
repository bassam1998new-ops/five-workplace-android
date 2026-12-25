package space.thefive.workplace.core.shell

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import space.thefive.workplace.core.design.R as DesignR

enum class Tab(
    @param:StringRes val label: Int,
    @param:DrawableRes internal val icon: Int,
    @param:DrawableRes internal val openIcon: Int
) {
    Now(R.string.shell_tab_now, DesignR.drawable.design_ic_today, DesignR.drawable.design_ic_today_filled),
    Office(
        R.string.shell_tab_office,
        DesignR.drawable.design_ic_apartment,
        DesignR.drawable.design_ic_apartment_filled
    ),
    Chat(
        R.string.shell_tab_chat,
        DesignR.drawable.design_ic_chat_bubble,
        DesignR.drawable.design_ic_chat_bubble_filled
    ),
    Work(R.string.shell_tab_work, DesignR.drawable.design_ic_task_alt, DesignR.drawable.design_ic_task_alt_filled),
    Agents(
        R.string.shell_tab_agents,
        DesignR.drawable.design_ic_smart_toy,
        DesignR.drawable.design_ic_smart_toy_filled
    )
}
