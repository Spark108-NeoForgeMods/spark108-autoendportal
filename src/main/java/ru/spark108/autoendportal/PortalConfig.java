package ru.spark108.autoendportal;

import java.math.BigDecimal;
import ru.spark108.core.ConfigManager;
import ru.spark108.core.ConfigurationSection;

final class PortalConfig {
    static final String REWARD_AMOUNT = "giveMoneyAmount";
    static final String ECONOMY_PROVIDER = "economyProvider";

    private PortalConfig() {
    }

    static ConfigurationSection register() {
        ConfigurationSection section = new ConfigurationSection("autoendportal")
                .describe("Порталы в Край — награда",
                        "Выплата за первую победу над драконом в этом сохранении. Команда /autoendportal success засчитывает победу исполнителю.")
                .add(REWARD_AMOUNT, BigDecimal.ZERO,
                        "Сумма награды",
                        "Сколько единиц игровой валюты начислить победителю. Допустима дробная сумма. При значении 0 выплаты отключены.")
                .add(ECONOMY_PROVIDER, "vault",
                        "Провайдер экономики",
                        "ID сервиса, который начисляет награду. Для экономики Bukkit через Vault укажите vault. Учитывается регистр букв.");
        ConfigManager.register(section);
        return section;
    }
}
