package shop;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** DiscountRule 单元测试：覆盖 R1–R8，含会员日叠加、边界值与非法输入。 */
class DiscountRuleTest {

    private final DiscountRule rule = new DiscountRule();

    /** 2026-12-15 是周二（会员日）；2026-12-16 是周三（普通日）。 */
    private static final LocalDate MEMBER_DAY = LocalDate.of(2026, 12, 15);
    private static final LocalDate NORMAL_DAY = LocalDate.of(2026, 12, 16);

    static Stream<Arguments> validCases() {
        return Stream.of(
                // ---- 普通日：仅会员折扣（R1–R4）----
                Arguments.of("TC01 金卡小额", MemberType.GOLD, 500.00, NORMAL_DAY, Category.FRESH, 400.00),

                // ---- 会员日（周二）：普通会员 × 品类折扣（R5–R7）----
                Arguments.of("TC09 周二普通-生鲜小额", MemberType.NORMAL, 500.00, MEMBER_DAY, Category.FRESH, 440.00),

                // ---- 会员日：金卡 × 品类折扣 ----
                Arguments.of("TC14 周二金卡-生鲜", MemberType.GOLD, 500.00, MEMBER_DAY, Category.FRESH, 352.00),

                // ---- 会员日：银卡 × 品类折扣 ----
                Arguments.of("TC17 周二银卡-生鲜", MemberType.SILVER, 500.00, MEMBER_DAY, Category.FRESH, 396.00),

                // ---- 会员日 × 1000 元边界（R4 + R6 + R7）----
                Arguments.of("TC18 周二普通-生鲜-大额边界", MemberType.NORMAL, 1000.00, MEMBER_DAY, Category.FRESH, 836.00),
                Arguments.of("TC19 周二普通-洗护粮油-大额边界", MemberType.NORMAL, 1000.00, MEMBER_DAY, Category.DAILY, 807.50),
                Arguments.of("TC20 周二普通-其他-大额边界", MemberType.NORMAL, 1000.00, MEMBER_DAY, Category.OTHER, 950.00),

                // ---- 非周二普通会员金额边界（R4）----
                Arguments.of("BV01 普通会员-999.99-非周二", MemberType.NORMAL, 999.99, NORMAL_DAY, Category.OTHER, 999.99),
                Arguments.of("BV02 普通会员-1000.00-非周二", MemberType.NORMAL, 1000.00, NORMAL_DAY, Category.OTHER, 950.00),
                Arguments.of("BV03 普通会员-1000.01-非周二", MemberType.NORMAL, 1000.01, NORMAL_DAY, Category.OTHER, 950.01),

                // ---- 非周二品类不折扣 ----
                Arguments.of("TC21 银卡-非周二-洗护粮油", MemberType.SILVER, 500.00, NORMAL_DAY, Category.DAILY, 450.00),
                Arguments.of("TC22 普通-周二-其他", MemberType.NORMAL, 500.00, MEMBER_DAY, Category.OTHER, 500.00)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validCases")
    @DisplayName("合法输入：应付金额计算")
    void checkoutValid(String name, MemberType type, double amount,
                       LocalDate date, Category category, double expected) {
        assertEquals(expected, rule.checkout(type, amount, date, category), 1e-9, name);
    }

    @Test
    @DisplayName("非法输入：会员类型为空（R8）")
    void nullMemberType() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.checkout(null, 100, NORMAL_DAY, Category.FRESH));
    }

    @Test
    @DisplayName("非法输入：日期为空（R8）")
    void nullDate() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.checkout(MemberType.GOLD, 100, null, Category.FRESH));
    }

    @Test
    @DisplayName("非法输入：品类为空（R8）")
    void nullCategory() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.checkout(MemberType.GOLD, 100, NORMAL_DAY, null));
    }

    @Test
    @DisplayName("非法输入：金额为 0（R8）")
    void zeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.checkout(MemberType.GOLD, 0, NORMAL_DAY, Category.FRESH));
    }

    @Test
    @DisplayName("非法输入：金额为负数（R8）")
    void negativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> rule.checkout(MemberType.GOLD, -0.01, NORMAL_DAY, Category.FRESH));
    }
}