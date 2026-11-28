package com.omnistore.service;

import com.omnistore.config.CacheConfig;
import com.omnistore.dto.StoreConfigDto;
import com.omnistore.model.*;
import com.omnistore.repository.CategoryRepository;
import com.omnistore.repository.ProductRepository;
import com.omnistore.repository.StoreConfigRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class StorePresetService {

    private final StoreConfigRepository storeConfigRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public StorePresetService(StoreConfigRepository storeConfigRepository,
                              CategoryRepository categoryRepository,
                              ProductRepository productRepository) {
        this.storeConfigRepository = storeConfigRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @CacheEvict(value = {
            CacheConfig.CACHE_STORE_CONFIG,
            CacheConfig.CACHE_CATEGORIES,
            CacheConfig.CACHE_PRODUCTS,
            CacheConfig.CACHE_FACETS
    }, allEntries = true)
    @Transactional
    public StoreConfigDto applyPreset(String presetKey) {
        String key = presetKey == null ? "" : presetKey.trim().toUpperCase(Locale.ROOT);
        if (!Set.of("FASHION", "TECH", "DECOR").contains(key)) {
            throw new IllegalArgumentException("Ngành hàng mẫu không hợp lệ: " + presetKey + ". Chỉ hỗ trợ: FASHION, TECH, DECOR.");
        }

        // Clear existing catalog before inserting the new industry sample data
        productRepository.deleteAllInBatch();
        categoryRepository.deleteAllInBatch();

        StoreConfig config = storeConfigRepository.findByConfigKey(StoreConfigService.DEFAULT_CONFIG_KEY)
                .orElseGet(() -> {
                    StoreConfig fresh = new StoreConfig();
                    fresh.setConfigKey(StoreConfigService.DEFAULT_CONFIG_KEY);
                    return fresh;
                });

        switch (key) {
            case "FASHION" -> seedFashion(config);
            case "TECH" -> seedTech(config);
            case "DECOR" -> seedDecor(config);
        }

        StoreConfig saved = storeConfigRepository.save(config);
        return StoreConfigService.toDto(saved);
    }

    private void seedFashion(StoreConfig config) {
        config.setShopName("ATELIER NOIR");
        config.setSlogan("Tối giản trong đường cắt, tinh tế trong từng chất liệu tự nhiên.");
        config.setLogoUrl("https://images.unsplash.com/photo-1558769132-cb1aea458c5e?auto=format&fit=crop&w=160&q=80");
        config.setActivePreset("FASHION");
        config.setThemeConfig(new ThemeConfig(
                "minimal",
                "#18181b",
                "#b45309",
                "#fafaf9",
                "#ffffff",
                "#18181b",
                "Be Vietnam Pro",
                12,
                "grid"
        ));
        config.setHeroBanners(List.of(
                new HeroBanner(
                        "BST THU ĐÔNG 2026",
                        "Phong cách tối giản cho nhịp sống đô thị",
                        "Chất liệu Linen hữu cơ và Cotton cao cấp, dễ phối đồ mỗi ngày với phom dáng chuẩn mực.",
                        "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?auto=format&fit=crop&w=1400&q=80",
                        "Khám phá ngay",
                        "#catalog"
                ),
                new HeroBanner(
                        "ƯU ĐÃI THÀNH VIÊN",
                        "Giảm đến 25% dòng áo khoác thiết kế",
                        "Miễn phí đổi size trong 14 ngày và giao hàng hỏa tốc nội thành.",
                        "https://images.unsplash.com/photo-1445205170230-053b83016050?auto=format&fit=crop&w=1400&q=80",
                        "Xem ưu đãi",
                        "#catalog"
                )
        ));
        config.setContactInfo(new ContactInfo(
                "hello@ateliernoir.vn",
                "0901 234 567",
                "42 Thảo Điền, TP. Thủ Đức, TP.HCM",
                "@ateliernoir.vn"
        ));

        List<CategoryAttributeField> fashionSchema = List.of(
                new CategoryAttributeField("Kích cỡ", "multi", "VD: S, M, L, XL", List.of("S", "M", "L", "XL")),
                new CategoryAttributeField("Màu sắc", "multi", "VD: Đen tuyền, Trắng sữa, Be cát", List.of("Đen tuyền", "Trắng sữa", "Be cát", "Xám chì")),
                new CategoryAttributeField("Chất liệu", "text", "VD: 100% Linen Bỉ", List.of()),
                new CategoryAttributeField("Phom dáng", "text", "VD: Relaxed Fit / Oversized", List.of())
        );

        Category outer = saveCategory("Áo Khoác", "ao-khoac", "Blazer, trench coat và áo khoác nhẹ", "🧥", 1, fashionSchema);
        Category tops = saveCategory("Áo Sơ Mi & Thun", "ao-so-mi-thun", "Thiết kế cơ bản từ Linen và Cotton", "👕", 2, fashionSchema);
        Category bottoms = saveCategory("Quần & Chân Váy", "quan-chan-vay", "Quần âu ống rộng, denim và chân váy", "👖", 3, fashionSchema);
        Category acc = saveCategory("Phụ Kiện", "phu-kien", "Túi da, thắt lưng và mũ tối giản", "👜", 4, fashionSchema);

        saveProduct(outer, "Áo Blazer Linen Dáng Suông", "ao-blazer-linen-dang-suong",
                "Áo blazer 2 lớp may từ vải Linen Bỉ thoáng nhẹ, giữ phom tự nhiên cho cả công sở lẫn dạo phố.",
                new BigDecimal("1490000"), new BigDecimal("1850000"),
                "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1591047139829-d91aecb6caea?auto=format&fit=crop&w=800&q=80"),
                attrs("Kích cỡ", List.of("S", "M", "L"), "Màu sắc", List.of("Be cát", "Đen tuyền"), "Chất liệu", "100% Linen Bỉ", "Phom dáng", "Relaxed Fit"),
                24, true);

        saveProduct(tops, "Áo Sơ Mi Cotton Poplin Cổ Đức", "ao-so-mi-cotton-poplin",
                "Sơ mi cotton dệt mật độ cao, ít nhăn, mềm mịn trên da với đường may giấu cúc tinh tế.",
                new BigDecimal("690000"), new BigDecimal("850000"),
                "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1596755094514-f87e34085b2c?auto=format&fit=crop&w=800&q=80"),
                attrs("Kích cỡ", List.of("S", "M", "L", "XL"), "Màu sắc", List.of("Trắng sữa", "Xanh nhạt"), "Chất liệu", "Cotton Poplin", "Phom dáng", "Regular Fit"),
                40, true);

        saveProduct(bottoms, "Quần Âu Ống Suông Xếp Ly", "quan-au-ong-suong-xep-ly",
                "Thiết kế cạp cao tôn dáng, chất vải tuysi rũ nhẹ tạo chuyển động thanh lịch khi di chuyển.",
                new BigDecimal("890000"), null,
                "https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1594633312681-425c7b97ccd1?auto=format&fit=crop&w=800&q=80"),
                attrs("Kích cỡ", List.of("S", "M", "L"), "Màu sắc", List.of("Đen tuyền", "Xám chì"), "Chất liệu", "Tuysi cao cấp", "Phom dáng", "Wide Leg"),
                18, true);

        saveProduct(tops, "Áo Thun Heavyweight 280GSM", "ao-thun-heavyweight-280gsm",
                "Áo thun cotton dày dặn chuẩn streetwear tối giản, cổ bo dày không bai dão sau nhiều lần giặt.",
                new BigDecimal("420000"), new BigDecimal("490000"),
                "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=800&q=80"),
                attrs("Kích cỡ", List.of("M", "L", "XL"), "Màu sắc", List.of("Trắng sữa", "Đen tuyền", "Xám chì"), "Chất liệu", "Cotton 280GSM", "Phom dáng", "Oversized"),
                65, false);

        saveProduct(outer, "Áo Khoác Trench Coat Kháng Nước", "ao-khoac-trench-coat",
                "Trench coat dáng dài phong cách cổ điển, lớp phủ trượt nước nhẹ phù hợp thời tiết giao mùa.",
                new BigDecimal("2190000"), new BigDecimal("2650000"),
                "https://images.unsplash.com/photo-1539533018447-63fcce2678e3?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1539533018447-63fcce2678e3?auto=format&fit=crop&w=800&q=80"),
                attrs("Kích cỡ", List.of("S", "M", "L"), "Màu sắc", List.of("Be cát"), "Chất liệu", "Kaki Gabardine", "Phom dáng", "Relaxed Fit"),
                12, true);

        saveProduct(acc, "Túi Tote Da Mềm Minimal", "tui-tote-da-mem-minimal",
                "Đựng vừa laptop 14 inch, ngăn khóa kéo tiện lợi, hoàn thiện đường viền sơn tay tỉ mỉ.",
                new BigDecimal("1150000"), null,
                "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=800&q=80"),
                attrs("Kích cỡ", List.of("One Size"), "Màu sắc", List.of("Đen tuyền", "Nâu Espresso"), "Chất liệu", "Da Microfiber cao cấp", "Phom dáng", "Structured"),
                30, false);
    }

    private void seedTech(StoreConfig config) {
        config.setShopName("NEXUS GEAR");
        config.setSlogan("Hiệu năng chuẩn mực cho lập trình, sáng tạo và góc máy tương lai.");
        config.setLogoUrl("https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=160&q=80");
        config.setActivePreset("TECH");
        config.setThemeConfig(new ThemeConfig(
                "tech-dark",
                "#38bdf8",
                "#818cf8",
                "#090d16",
                "#111827",
                "#f8fafc",
                "Space Grotesk",
                10,
                "grid"
        ));
        config.setHeroBanners(List.of(
                new HeroBanner(
                        "FLAGSHIP SETUP 2026",
                        "Nâng cấp góc máy chuẩn Pro Developer",
                        "Laptop hiệu năng cao, bàn phím cơ custom CNC và màn hình 4K chuẩn màu chính hãng.",
                        "https://images.unsplash.com/photo-1593640408182-31c70c8268f5?auto=format&fit=crop&w=1400&q=80",
                        "Mua ngay",
                        "#catalog"
                ),
                new HeroBanner(
                        "BẢO HÀNH 1 ĐỔI 1",
                        "An tâm tuyệt đối với gói Nexus Care+",
                        "Hỗ trợ kỹ thuật 24/7, trả góp 0% và giao hỏa tốc 2 giờ tại TP.HCM & Hà Nội.",
                        "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=1400&q=80",
                        "Xem sản phẩm",
                        "#catalog"
                )
        ));
        config.setContactInfo(new ContactInfo(
                "support@nexusgear.vn",
                "1900 8868",
                "128 Cách Mạng Tháng 8, Quận 3, TP.HCM",
                "@nexusgear.lab"
        ));

        List<CategoryAttributeField> laptopSchema = List.of(
                new CategoryAttributeField("RAM", "multi", "VD: 16GB, 32GB LPDDR5X", List.of("16GB", "32GB LPDDR5X")),
                new CategoryAttributeField("Lưu trữ", "multi", "VD: 512GB NVMe, 1TB NVMe Gen4", List.of("512GB NVMe", "1TB NVMe Gen4")),
                new CategoryAttributeField("Kết nối", "text", "VD: Thunderbolt 4 / Wi-Fi 7", List.of()),
                new CategoryAttributeField("Bảo hành", "text", "VD: 24 tháng chính hãng", List.of())
        );
        List<CategoryAttributeField> gearSchema = List.of(
                new CategoryAttributeField("Switch", "multi", "VD: Linear Cream, Tactile Boba", List.of("Linear Cream", "Tactile Boba", "Silent Peach")),
                new CategoryAttributeField("Kết nối", "text", "VD: Bluetooth 5.3 / 2.4GHz / USB-C", List.of()),
                new CategoryAttributeField("Pin", "text", "VD: 4000mAh / 60 giờ", List.of()),
                new CategoryAttributeField("Bảo hành", "text", "VD: 12 tháng 1 đổi 1", List.of())
        );

        Category laptop = saveCategory("Laptop & Workstation", "laptop-workstation", "Máy tính xách tay hiệu năng cao", "💻", 1, laptopSchema);
        Category keyboard = saveCategory("Bàn Phím Cơ", "ban-phim-co", "Bàn phím CNC, hotswap và keycap", "⌨️", 2, gearSchema);
        Category audio = saveCategory("Âm Thanh", "am-thanh", "Tai nghe chống ồn và DAC/AMP", "🎧", 3, gearSchema);
        Category monitor = saveCategory("Màn Hình & Phụ Kiện", "man-hinh-phu-kien", "Màn hình 4K, hub Thunderbolt", "🖥️", 4, gearSchema);

        saveProduct(laptop, "ZenBook Pro 14 OLED Ultra", "zenbook-pro-14-oled",
                "Màn hình 3K OLED 120Hz chuẩn 100% DCI-P3, thiết kế vỏ nhôm nguyên khối chỉ 1.45kg.",
                new BigDecimal("34990000"), new BigDecimal("38990000"),
                "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=800&q=80"),
                attrs("RAM", "32GB LPDDR5X", "Lưu trữ", "1TB NVMe Gen4", "Kết nối", "Thunderbolt 4 / Wi-Fi 7", "Bảo hành", "24 tháng chính hãng"),
                14, true);

        saveProduct(keyboard, "Bàn Phím Cơ KeyPro 75% Aluminum", "ban-phim-co-keypro-75",
                "Khung nhôm CNC nguyên khối, gasket mount êm ái, hỗ trợ QMK/VIA và 3 chế độ kết nối không dây.",
                new BigDecimal("3290000"), new BigDecimal("3790000"),
                "https://images.unsplash.com/photo-1595225476474-87563907a212?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1595225476474-87563907a212?auto=format&fit=crop&w=800&q=80"),
                attrs("Switch", List.of("Linear Cream", "Tactile Boba"), "Kết nối", "Bluetooth 5.3 / 2.4GHz / USB-C", "Pin", "4000mAh", "Bảo hành", "12 tháng 1 đổi 1"),
                35, true);

        saveProduct(audio, "Tai Nghe Chống Ồn Studio ANC Pro", "tai-nghe-studio-anc-pro",
                "Chống ồn chủ động -48dB, driver 40mm Hi-Res LDAC, thời lượng pin lên đến 60 giờ liên tục.",
                new BigDecimal("6490000"), new BigDecimal("7290000"),
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80"),
                attrs("Kết nối", "Bluetooth 5.3 / USB-C", "Pin", "60 giờ phát nhạc", "Chống ồn", "Hybrid ANC -48dB", "Bảo hành", "24 tháng chính hãng"),
                22, true);

        saveProduct(monitor, "Màn Hình 27\" 4K IPS USB-C 90W", "man-hinh-27-4k-usbc",
                "Độ phân giải 3840x2160 sắc nét, cân màu Delta E < 2 từ nhà máy, sạc ngược laptop qua 1 sợi cáp.",
                new BigDecimal("11490000"), new BigDecimal("12900000"),
                "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80"),
                attrs("Độ phân giải", "4K UHD 60Hz", "Kết nối", "USB-C 90W / HDMI 2.1 / DP", "Độ phủ màu", "99% sRGB / 95% DCI-P3", "Bảo hành", "36 tháng chính hãng"),
                11, true);

        saveProduct(monitor, "Chuột Không Dây Ergo Master 8K", "chuot-khong-day-ergo-8k",
                "Cảm biến quang học 26.000 DPI, trọng lượng siêu nhẹ 54g, con lăn từ tính cuộn siêu mượt.",
                new BigDecimal("2190000"), null,
                "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=800&q=80"),
                attrs("Kết nối", "Bluetooth 5.3 / 2.4GHz / USB-C", "Pin", "90 giờ sử dụng", "Trọng lượng", "54g siêu nhẹ", "Bảo hành", "24 tháng chính hãng"),
                48, false);

        saveProduct(laptop, "Dock Thunderbolt 4 12-in-1 Pro", "dock-thunderbolt-4-12in1",
                "Mở rộng 2 màn hình 4K, khe thẻ SD UHS-II, LAN 2.5Gbps và cấp nguồn 96W ổn định.",
                new BigDecimal("4250000"), new BigDecimal("4800000"),
                "https://images.unsplash.com/photo-1625842268584-8f3296236761?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1625842268584-8f3296236761?auto=format&fit=crop&w=800&q=80"),
                attrs("Kết nối", "Thunderbolt 4 / USB-C", "Công suất sạc", "96W PD", "Vỏ máy", "Hợp kim nhôm tản nhiệt", "Bảo hành", "12 tháng 1 đổi 1"),
                27, false);
    }

    private void seedDecor(StoreConfig config) {
        config.setShopName("MỘC & GỐM Home");
        config.setSlogan("Gói ghém bình yên và ánh sáng dịu dàng vào từng góc nhỏ của tổ ấm.");
        config.setLogoUrl("https://images.unsplash.com/photo-1616486338812-3dadae4b4ace?auto=format&fit=crop&w=160&q=80");
        config.setActivePreset("DECOR");
        config.setThemeConfig(new ThemeConfig(
                "pastel",
                "#5c7457",
                "#d9826c",
                "#fbf8f3",
                "#ffffff",
                "#2e2925",
                "Quicksand",
                20,
                "editorial"
        ));
        config.setHeroBanners(List.of(
                new HeroBanner(
                        "BỘ SƯU TẬP JAPANDI",
                        "Chạm vào sự an yên từ gốm thủ công và gỗ mộc",
                        "Từng món đồ trang trí được tuyển chọn kỹ lưỡng, mang hơi thở tự nhiên cho phòng khách và góc làm việc.",
                        "https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?auto=format&fit=crop&w=1400&q=80",
                        "Khám phá bộ sưu tập",
                        "#catalog"
                ),
                new HeroBanner(
                        "GÓI QUÀ TẶNG MIỄN PHÍ",
                        "Quà tân gia tinh tế & thơm dịu",
                        "Kèm thiệp viết tay và hộp giấy kraft tái chế cho mọi đơn hàng từ 500.000đ.",
                        "https://images.unsplash.com/photo-1616486029423-aaa4789e8c9a?auto=format&fit=crop&w=1400&q=80",
                        "Chọn quà ngay",
                        "#catalog"
                )
        ));
        config.setContactInfo(new ContactInfo(
                "chao@mocvagom.vn",
                "0938 456 789",
                "19 Xuân Thủy, Thảo Điền, TP.HCM",
                "@mocvagom.home"
        ));

        List<CategoryAttributeField> decorSchema = List.of(
                new CategoryAttributeField("Chất liệu", "text", "VD: Gốm đất nung thủ công / Gỗ sồi", List.of()),
                new CategoryAttributeField("Không gian", "multi", "VD: Phòng khách, Phòng ngủ, Bàn làm việc", List.of("Phòng khách", "Phòng ngủ", "Bàn làm việc")),
                new CategoryAttributeField("Phong cách", "text", "VD: Wabi-Sabi / Japandi / Bắc Âu", List.of()),
                new CategoryAttributeField("Kích thước", "text", "VD: Cao 24cm x Đường kính 14cm", List.of())
        );

        Category ceramic = saveCategory("Gốm Sứ Thủ Công", "gom-su-thu-cong", "Bình hoa, cốc tách men mộc", "🏺", 1, decorSchema);
        Category lighting = saveCategory("Đèn Trang Trí", "den-trang-tri", "Đèn ngủ, đèn bàn ánh sáng ấm", "💡", 2, decorSchema);
        Category candle = saveCategory("Nến Thơm & Tinh Dầu", "nen-thom-tinh-dau", "Hương gỗ, trà trắng và cam bergamot", "🕯️", 3, decorSchema);
        Category textile = saveCategory("Vải & Thảm Decor", "vai-tham-decor", "Gối tựa linen, khăn trải bàn và thảm dệt", "🧶", 4, decorSchema);

        saveProduct(ceramic, "Bình Hoa Gốm Men Mộc Wabi-Sabi", "binh-hoa-gom-wabi-sabi",
                "Chế tác thủ công trên bàn xoay với bề mặt men nhám tự nhiên, nổi bật khi cắm cành khô hoặc hoa tươi.",
                new BigDecimal("540000"), new BigDecimal("650000"),
                "https://images.unsplash.com/photo-1578749556568-bc2c40e68b61?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1578749556568-bc2c40e68b61?auto=format&fit=crop&w=800&q=80"),
                attrs("Chất liệu", "Gốm đất nung thủ công", "Không gian", List.of("Phòng khách", "Bàn làm việc"), "Phong cách", "Wabi-Sabi", "Kích thước", "Cao 24cm x Đường kính 14cm"),
                19, true);

        saveProduct(lighting, "Đèn Bàn Nấm Thủy Tinh Mờ", "den-ban-nam-thuy-tinh",
                "Chao đèn thủy tinh thổi thủ công tán sáng dịu mắt, tích hợp nút vặn tăng giảm độ sáng 3 mức ấm.",
                new BigDecimal("1290000"), new BigDecimal("1550000"),
                "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80"),
                attrs("Chất liệu", "Thủy tinh mờ & Đế gỗ sồi", "Không gian", List.of("Phòng ngủ", "Bàn làm việc"), "Phong cách", "Bắc Âu", "Kích thước", "Cao 30cm x Đường kính 20cm"),
                15, true);

        saveProduct(candle, "Nến Thơm Sáp Đậu Nành — Trà Trắng & Gỗ Tuyết Tùng", "nen-thom-tra-trang-go-tuyet-tung",
                "100% sáp đậu nành thiên nhiên và tinh dầu nguyên chất, bấc gỗ tạo tiếng tách nhẹ thư giãn suốt 45 giờ.",
                new BigDecimal("360000"), null,
                "https://images.unsplash.com/photo-1602607616888-9025f6a11632?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1602607616888-9025f6a11632?auto=format&fit=crop&w=800&q=80"),
                attrs("Chất liệu", "Sáp đậu nành tự nhiên", "Không gian", List.of("Phòng ngủ", "Phòng khách"), "Phong cách", "Japandi", "Thời gian đốt", "45 giờ"),
                42, true);

        saveProduct(textile, "Bộ 2 Gối Tựa Lưng Linen Dệt Nổi", "goi-tua-lung-linen",
                "Vỏ gối Linen pha cotton mềm mát kèm ruột bông microfiber đàn hồi êm ái, dễ tháo giặt.",
                new BigDecimal("490000"), new BigDecimal("580000"),
                "https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1584100936595-c0654b55a2e2?auto=format&fit=crop&w=800&q=80"),
                attrs("Chất liệu", "Linen & Cotton tự nhiên", "Không gian", List.of("Phòng khách", "Phòng ngủ"), "Phong cách", "Bắc Âu", "Kích thước", "45cm x 45cm"),
                28, false);

        saveProduct(ceramic, "Khay Gỗ Sồi Đựng Trà & Phụ Kiện", "khay-go-soi-dung-tra",
                "Gia công từ gỗ sồi nguyên tấm phủ dầu lau thực vật an toàn, bo góc mềm mại.",
                new BigDecimal("420000"), null,
                "https://images.unsplash.com/photo-1610701596007-11502861dcfa?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1610701596007-11502861dcfa?auto=format&fit=crop&w=800&q=80"),
                attrs("Chất liệu", "Gỗ sồi tự nhiên", "Không gian", List.of("Phòng khách", "Bàn làm việc"), "Phong cách", "Japandi", "Kích thước", "32cm x 20cm"),
                33, false);

        saveProduct(lighting, "Gương Soi Toàn Thân Viền Gỗ Cong", "guong-soi-vien-go-cong",
                "Kính Bỉ tráng bạc 5mm cho hình ảnh trong suốt không méo, viền gỗ tần bì uốn cong thanh thoát.",
                new BigDecimal("1890000"), new BigDecimal("2250000"),
                "https://images.unsplash.com/photo-1618220179428-22790b461013?auto=format&fit=crop&w=800&q=80",
                List.of("https://images.unsplash.com/photo-1618220179428-22790b461013?auto=format&fit=crop&w=800&q=80"),
                attrs("Chất liệu", "Gỗ sồi tự nhiên", "Không gian", List.of("Phòng ngủ", "Phòng khách"), "Phong cách", "Wabi-Sabi", "Kích thước", "165cm x 55cm"),
                9, true);
    }

    private Category saveCategory(String name, String slug, String description, String icon, int order,
                                  List<CategoryAttributeField> attributeSchema) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setDescription(description);
        c.setIcon(icon);
        c.setDisplayOrder(order);
        c.setAttributeSchema(attributeSchema);
        c.setIsActive(true);
        return categoryRepository.save(c);
    }

    private void saveProduct(Category category, String name, String slug, String description,
                             BigDecimal price, BigDecimal originalPrice,
                             String thumbnailUrl, List<String> gallery,
                             Map<String, Object> attributes, int stock, boolean featured) {
        Product p = new Product();
        p.setCategory(category);
        p.setName(name);
        p.setSlug(slug);
        p.setDescription(description);
        p.setPrice(price);
        p.setOriginalPrice(originalPrice);
        p.setCurrency("VND");
        p.setThumbnailUrl(thumbnailUrl);
        p.setGallery(gallery);
        p.setAttributes(attributes);
        p.setStockQuantity(stock);
        p.setIsFeatured(featured);
        p.setIsActive(true);
        productRepository.save(p);
    }

    private Map<String, Object> attrs(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length - 1; i += 2) {
            map.put(pairs[i].toString(), pairs[i + 1]);
        }
        return map;
    }
}
