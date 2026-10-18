package com.APi.LiveScore.notification;

/**
 * Bildirim türleri. Kullanıcı ayarlarda her birini ayrı ayrı açıp kapatabilir.
 * ANY: sadece ana "bildirimler açık mı" anahtarına bakar.
 */
public enum NotificationType {
	GOAL,          // gol, VAR ve diğer maç olayları
	MATCH_STATUS,  // maç başladı / maç bitti
	LINEUPS,       // kadrolar açıklandı
	UPCOMING,      // maça 30 dk / 1 saat kaldı
	ANY
}
