package com.motionclub.backend.service;

import com.motionclub.backend.dto.request.FavoriteMealRequest;
import com.motionclub.backend.dto.response.FavoriteMealResponse;
import com.motionclub.backend.entity.FavoriteMeal;
import com.motionclub.backend.entity.RunnerProfile;
import com.motionclub.backend.exception.ConflictException;
import com.motionclub.backend.exception.ResourceNotFoundException;
import com.motionclub.backend.repository.FavoriteMealRepository;
import com.motionclub.backend.repository.RunnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FavoriteMealService {

    private static final int MAX_FAVORITES = 5;

    private final FavoriteMealRepository favoriteMealRepository;
    private final RunnerProfileRepository runnerProfileRepository;

    @Transactional(readOnly = true)
    public List<FavoriteMealResponse> listFavorites(Long userId) {
        RunnerProfile runner = getRunnerProfile(userId);
        return favoriteMealRepository
                .findAllByRunnerProfileIdOrderByCreatedAtDesc(runner.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public FavoriteMealResponse addFavorite(Long userId, FavoriteMealRequest request) {
        RunnerProfile runner = getRunnerProfile(userId);
        String foodName = request.getFoodName().trim();

        Optional<FavoriteMeal> existing = favoriteMealRepository.findByRunnerProfileIdAndFoodNameIgnoreCase(runner.getId(), foodName);
        if (existing.isPresent()) {
            return mapToResponse(existing.get());
        }

        if (favoriteMealRepository.countByRunnerProfileId(runner.getId()) >= MAX_FAVORITES) {
            throw new ConflictException("You can save up to " + MAX_FAVORITES + " favorite meals. Remove one to add a new favorite.");
        }

        FavoriteMeal favorite = FavoriteMeal.builder()
                .runnerProfile(runner)
                .foodName(foodName)
                .calories(request.getCalories())
                .proteinG(request.getProteinG())
                .carbsG(request.getCarbsG())
                .fatG(request.getFatG())
                .build();

        return mapToResponse(favoriteMealRepository.save(favorite));
    }

    @Transactional
    public void deleteFavorite(Long userId, Long favoriteId) {
        RunnerProfile runner = getRunnerProfile(userId);

        FavoriteMeal fav = favoriteMealRepository
                .findByIdAndRunnerProfileId(favoriteId, runner.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Favorite meal not found with id: " + favoriteId));

        favoriteMealRepository.delete(fav);
    }

    private RunnerProfile getRunnerProfile(Long userId) {
        return runnerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Runner profile not found for user: " + userId));
    }

    private FavoriteMealResponse mapToResponse(FavoriteMeal fav) {
        return FavoriteMealResponse.builder()
                .id(fav.getId())
                .foodName(fav.getFoodName())
                .calories(fav.getCalories())
                .proteinG(fav.getProteinG())
                .carbsG(fav.getCarbsG())
                .fatG(fav.getFatG())
                .createdAt(fav.getCreatedAt())
                .build();
    }
}
