package ru.spark108.autoendportal;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.regex.Pattern;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import ru.spark108.core.ConfigManager;
import ru.spark108.core.ConfigurationSection;

final class PortalPhrases {
    static final String DEFEAT_MESSAGE = "dragonDefeatMessage";
    static final String DEFEAT_KILLER_MESSAGE = "dragonDefeatKillerMessage";
    static final String REWARD_MESSAGE = "dragonDefeatGiveMoneyMessage";
    static final String REWARD_KILLER_MESSAGE = "dragonDefeatGiveMoneyKillerMessage";
    static final String INACTIVE_PORTAL_MESSAGE = "inactivePortalMessage";

    private static final Pattern COLOR_CODE = Pattern.compile("(?i)&([0-9a-fk-or])");
    private final ConfigurationSection section;

    private PortalPhrases(ConfigurationSection section) {
        this.section = section;
    }

    static PortalPhrases register() {
        ConfigurationSection section = new ConfigurationSection("autoendportal", "phrase")
                .describe("Порталы в Энд — сообщения",
                        "Тексты о победе, порталах и командах /autoendportal. Для цвета и оформления используйте коды &a, &l, &r и другие.")
                .add(DEFEAT_MESSAGE, "&cДракон Края повержен! &6Открыт доступ в край со спавна.",
                        "Победа без выплаты",
                        "Объявление для остальных игроков и консоли. {player} — имя победителя или «неизвестный игрок». "
                                + "Вместо {money} будет пустая строка.")
                .add(DEFEAT_KILLER_MESSAGE, "&cДракон Края повержен! &6Вы открыли доступ в край, портал находится на спауне.",
                        "Победителю без выплаты",
                        "Личное сообщение, если награда отключена или выплатить её не удалось. {player} — имя победителя. "
                                + "Вместо {money} будет пустая строка.")
                .add(REWARD_MESSAGE, "&cДракон Края повержен! &6Открыт доступ в край со спавна. "
                        + "&6Игрок &b{player} &6получил дополнительную награду.",
                        "Победа с выплатой",
                        "Объявление для остальных игроков и консоли после выплаты. {player} — имя победителя, {money} — "
                                + "сумма без названия валюты.")
                .add(REWARD_KILLER_MESSAGE, "&cДракон Края повержен! &6Открыт доступ в край со спавна. "
                        + "&6Вы получили дополнительную награду: &a{money} монет.",
                        "Победителю о выплате",
                        "Личное сообщение после начисления награды. {player} — имя победителя, {money} — сумма без названия валюты.")
                .add(INACTIVE_PORTAL_MESSAGE, "&cПортал в Край ещё не активирован. &6Сначала победите дракона Края.",
                        "Вход в закрытый портал",
                        "Предупреждение при входе до победы над драконом. {player} — имя вошедшего. Между сообщениями "
                                + "одному игроку проходит не менее 60 тиков (3 с при 20 TPS).")
                .add("command.usage", "/autoendportal <pos1|pos2|clear|set|list|delete <id>|reset|success>",
                        "Синтаксис команды",
                        "Подсказка при ошибке в аргументах /autoendportal. В примере <id> обозначает номер портала.")
                .add("command.help.heading", "Команды",
                        "Заголовок справки",
                        "Строка над списком подкоманд при вызове /autoendportal без аргументов.")
                .add("command.help.pos1", "Отметить первую точку выделения.",
                        "Справка по pos1",
                        "Подпись к команде выбора первой точки области портала.")
                .add("command.help.pos2", "Отметить вторую точку выделения.",
                        "Справка по pos2",
                        "Подпись к команде выбора второй точки области портала.")
                .add("command.help.clear", "Снять текущее выделение.",
                        "Справка по clear",
                        "Подпись к команде снятия выделения без удаления зарегистрированных порталов.")
                .add("command.help.set", "Зарегистрировать выделение высотой в один блок.",
                        "Справка по set",
                        "Подпись к команде регистрации портала в выделенной области высотой в один блок.")
                .add("command.help.list", "Показать ID, измерение, координаты и статус порталов.",
                        "Справка по list",
                        "Подпись к команде просмотра зарегистрированных порталов и их состояния.")
                .add("command.help.delete", "Удалить портал по ID.",
                        "Справка по delete",
                        "Подпись к команде удаления портала по номеру. Обозначение <id> уже есть в строке команды.")
                .add("command.help.reset", "Сбросить победу над драконом и деактивировать порталы.",
                        "Справка по reset",
                        "Подпись к команде сброса победы и отключения порталов до следующей победы.")
                .add("command.help.success", "Засчитать победу, открыть порталы и получить настроенную награду.",
                        "Справка по success",
                        "Подпись к команде, которая засчитывает победу исполнителю, открывает порталы и запускает выдачу награды.")
                .add("command.worldEditUnavailable", "Не удалось обратиться к WorldEdit. Проверьте совместимость с сервером.",
                        "Ошибка WorldEdit",
                        "Сообщение при сбое обращения к WorldEdit во время работы с выделением.")
                .add("command.selectionMissing", "Сначала полностью выделите область в WorldEdit в этом измерении.",
                        "Нет выделения WorldEdit",
                        "Ошибка при регистрации портала, если в текущем измерении область не выделена полностью или пуста.")
                .add("command.nativeSelectionMissing", "Поставьте обе точки через /autoendportal pos1 и /autoendportal pos2 в этом измерении.",
                        "Неполное выделение",
                        "Ошибка при регистрации портала без WorldEdit, если в текущем измерении не хватает точки pos1 или pos2.")
                .add("command.positionSet", "Точка {position} установлена в ({x}, {y}, {z}).",
                        "Точка установлена",
                        "Подтверждение выбора точки. {position} — pos1 или pos2, {x}, {y} и {z} — координаты блока.")
                .add("command.selectionCleared", "Выделение снято.",
                        "Выделение снято",
                        "Подтверждение снятия встроенного выделения командой clear.")
                .add("command.selectionShape", "Область размещения портала должна иметь прямоугольную или цилиндрическую форму высотой не более 1 блока.",
                        "Неверная форма области",
                        "Ошибка, если область имеет неподходящую форму или её высота превышает один блок.")
                .add("command.selectionBounds", "Выделение выходит за границы координат мира.",
                        "За пределами мира",
                        "Ошибка, если координаты выделения выходят за допустимые границы измерения.")
                .add("command.setWaiting", "Портал №{id} зарегистрирован. Он откроется после победы над драконом Края.",
                        "Портал ожидает победы",
                        "Ответ на set, если дракон ещё не побеждён. {id} — номер зарегистрированного портала.")
                .add("command.setBuilding", "Портал №{id} зарегистрирован. Начинается установка блоков.",
                        "Начало установки",
                        "Ответ на set, если победа уже засчитана, но не все блоки портала установлены. {id} — номер портала.")
                .add("command.setActive", "Портал №{id} активирован.",
                        "Портал сразу открыт",
                        "Ответ на set, если портал уже активен в момент регистрации. {id} — номер портала.")
                .add("command.listEntry", "№{id} | Измерение {dimension} | ({minX}, {y}, {minZ}) — ({maxX}, {y}, {maxZ}) | {state}",
                        "Строка списка порталов",
                        "Для каждой строки list подставляются {id} — номер, {dimension} — ID измерения, {minX}, {minZ}, {maxX}, {maxZ} — "
                                + "границы в блоках, {y} — высота в блоках, {state} — состояние.")
                .add("command.state.waiting", "Ожидает победы над драконом",
                        "Статус ожидания",
                        "Подставляется вместо {state} в списке порталов до победы над драконом.")
                .add("command.state.building", "Устанавливается",
                        "Статус установки",
                        "Подставляется вместо {state} в списке, пока устанавливаются блоки портала.")
                .add("command.state.active", "Активен",
                        "Статус активности",
                        "Подставляется вместо {state} в списке, когда портал полностью открыт.")
                .add("command.state.deactivating", "Деактивируется",
                        "Статус отключения",
                        "Подставляется вместо {state} в списке, пока после сброса победы убираются блоки портала.")
                .add("command.listEmpty", "Зарегистрированных порталов нет.",
                        "Список порталов пуст",
                        "Ответ на list, если нет зарегистрированных порталов для показа.")
                .add("command.invalidId", "Укажите положительный целочисленный ID портала.",
                        "Неверный номер портала",
                        "Ошибка команды delete, если ID не является целым числом от 1 до 2 147 483 647.")
                .add("command.unknownId", "Портал №{id} не найден.",
                        "Портал не найден",
                        "Ошибка команды delete, если такого портала нет или он уже удаляется. {id} — введённый номер.")
                .add("command.deleted", "Портал №{id} удалён из списка.",
                        "Удаление портала",
                        "Подтверждение удаления портала из списка командой delete. {id} — номер удаляемого портала.")
                .add("command.reset", "Победа над драконом сброшена. Порталы снова откроются после следующей победы.",
                        "Сброс победы",
                        "Подтверждение команды reset. После сброса порталы снова откроются при следующей победе.")
                .add("command.alreadyDefeated", "Победа над драконом уже засчитана.",
                        "Повторная победа",
                        "Отказ при повторном вызове success, если победа уже засчитана. Повторной выплаты не будет.")
                .add("command.playerOnly", "Эту команду может выполнить только игрок.",
                        "Команда для игрока",
                        "Ошибка при вызове из консоли подкоманды, которую должен выполнить игрок.");
        ConfigManager.register(section);
        return new PortalPhrases(section);
    }

    String text(String key, Object... replacements) {
        String text = section.get(key, String.class);
        for (int index = 0; index < replacements.length; index += 2) {
            text = text.replace("{" + replacements[index] + "}", String.valueOf(replacements[index + 1]));
        }
        return COLOR_CODE.matcher(text).replaceAll("\u00a7$1");
    }

    MutableComponent message(String key, Object... replacements) {
        return Component.literal(text(key, replacements));
    }

    CommandSyntaxException error(String key, Object... replacements) {
        return new SimpleCommandExceptionType(message(key, replacements)).create();
    }
}
