package com.movieanalyser.controller;

import com.movieanalyser.dto.PageResponse;
import com.movieanalyser.dto.RecentReviewResponse;
import com.movieanalyser.mapper.PageMapper;
import com.movieanalyser.mapper.RecentReviewMapper;
import com.movieanalyser.service.RecentReviews;
import com.movieanalyser.service.ReviewFeedService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/**
 * Son yorumlar: {@code GET /api/reviews/recent}. Sabit yol olduğu için {@code /reviews/{id}}'den önce eşleşir.
 */
@Path("/reviews/recent")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class RecentReviewsResource {

    private ReviewFeedService feed;

    @Inject
    public RecentReviewsResource(ReviewFeedService feed) {
        this.feed = feed;
    }

    /** CDI'nin bu bean için proxy oluşturabilmesi için gerekli. */
    protected RecentReviewsResource() {
        // doğrudan kullanılmaz
    }

    /** {@code ?page=} varsayılan 1, {@code ?size=} varsayılan 20; en yeni yorum önce. */
    @GET
    public PageResponse<RecentReviewResponse> list(@QueryParam("page") String page, @QueryParam("size") String size) {
        RecentReviews recent = feed.listRecent(QueryParams.page(page), QueryParams.size(size));
        return PageMapper.toResponse(recent.reviews(),
                review -> RecentReviewMapper.toResponse(review, recent.movieOf(review), recent.userOf(review)));
    }
}
