package com.APi.LiveScore.config;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
public class ApiQuotaGuardTest {

	private ApiQuotaGuard guard(boolean paid, int dailyLimit, int backgroundReserve, int livePollMinutes) {
		return new ApiQuotaGuard(paid, dailyLimit, 3, backgroundReserve, livePollMinutes, 24);
	}
	
	
	//Burda odeme yapildigi durum icin test yapiyoruz
	@Test
	void paid_allowLivePoll() {
		ApiQuotaGuard g = guard(true, 20,20,20);
		boolean value = g.allowLivePoll();
		
		assertThat(value).isTrue();
	}
	
	//Burda odeme yapilmadi ama istek limitin bittigi bir durumu test ediyoruz
	@Test
	void freePlan_pollingDisabled_blocksLivePoll() {
		ApiQuotaGuard g = guard(false, 100, 40 , 0);
		boolean value = g.allowLivePoll();
		assertThat(value).isFalse();
	}
	
	@Test
	void freePlan_firstPoll_isAllowed() {
	    ApiQuotaGuard g = guard(false, 100, 40, 5);   // 5 dk aralık, kota bol
	    assertThat(g.allowLivePoll()).isTrue();
	}
	
	@Test 
	void freePlan_secondPoll_isBlocked() {
		ApiQuotaGuard g = guard(false, 100, 40, 5 );
		g.allowLivePoll();
		assertThat(g.allowLivePoll()).isFalse();
	}
	
	@Test
	void freePlan_reserveReached_blocksLivePoll() {
		ApiQuotaGuard g = guard(false, 50, 50, 0);
		assertThat(g.allowLivePoll()).isFalse();
	}
	
	@Test
	@ParameterizedTest
	@CsvSource({
		"https://x/fixtures?live=all,            600000",     // 10 dk
	    "https://x/standings?league=39,          21600000",   // 6 saat
	    "https://x/fixtures/headtohead?h2h=1-2,  86400000",   // 1 gün
	    "https://x/teams?id=33,                  604800000"   // 7 gün
	})
	void ttlMillisTest(String url, long expected) {
		assertThat(ApiQuotaGuard.ttlMillis(URI.create(url))).isEqualTo(expected);
	}
	
	@Test
	void freePlan_newGuard_reportsFullQuota() {
	    
	    ApiQuotaGuard g = guard(false, 100, 40, 0);

	    Map<String, Object> s = g.status();

	    
	    assertThat(s)
	        .containsEntry("plan", "free")//mapte bu deger var mi varsa degeri bu mu ?
	        .containsEntry("dailyLimit", 100)
	        .containsEntry("usedToday", 0)
	        .containsEntry("remaining", 100);
	}
	
}
