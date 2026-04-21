package com.APi.LiveScore.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.APi.LiveScore.persistence.entity.UserFavorite;


public interface UserFavoriteRepository{}

/*@Repository
public interface UserFavoriteRepository extends JpaRepository<UserFavorite, Long> {

    // 1. Temizleme İşlemi (ID ile silme zaten JpaRepository içinde 'deleteById' olarak var)
    // Ama özel bir durum için:
    void deleteByUserIdAndTeamId(String userId, Integer teamId);

    // 2. EN KRİTİK SORGUN: "Bu takımı favorileyen tüm kullanıcıların FCM Token'larını getir"
    // Gol olduğunda bu sorguyu çalıştırıp bildirim fırlatacağız.
    @Query("SELECT f.fcmToken FROM UserFavorite f WHERE f.teamId = :teamId")
    List<String> findAllTokensByTeamId(@Param("teamId") Integer teamId);

    // 3. Kullanıcının zaten bu takımı favorileyip favorilemediğini kontrol etmek için
    boolean existsByUserIdAndTeamId(String userId, Integer teamId);
}*/