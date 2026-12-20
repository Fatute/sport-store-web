package sportshop.servlet.cart;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dto.cart.ReviewCreateRequest;
import sportshop.dto.cart.ReviewPageResponse;
import sportshop.dto.cart.ReviewResponse;
import sportshop.dto.cart.ReviewUpdateRequest;
import sportshop.service.cart.CartService;
import sportshop.service.cart.ReviewService;

import java.io.IOException;

@WebServlet("/api/reviews")
public class ReviewServlet extends HttpServlet {
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String productId = req.getParameter("productId");
        ReviewPageResponse data = reviewService.list(productId);
        resp.setStatus(200);
        resp.setContentType("application/json;charset=UTF-8");
        // TODO: ghi JSON data
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; }
        try {
            ReviewCreateRequest body = null; // TODO: parse JSON bằng JsonUtil
            ReviewResponse data = reviewService.add(userId, body);
            resp.setStatus(201);
            resp.setContentType("application/json;charset=UTF-8");
            // TODO: ghi JSON data
        } catch (CartService.NotFoundException e) {
            resp.setStatus(404);
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; }
        try {
            ReviewUpdateRequest body = null; // TODO: parse JSON bằng JsonUtil
            ReviewResponse data = reviewService.update(userId, body);
            resp.setStatus(200);
            resp.setContentType("application/json;charset=UTF-8");
            // TODO: ghi JSON data
        } catch (SecurityException e) {
            resp.setStatus(403);
        } catch (CartService.NotFoundException e) {
            resp.setStatus(404);
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String userId = getUserId(req);
        if (userId == null) { resp.setStatus(401); return; }
        try {
            String reviewId = req.getParameter("reviewId");
            reviewService.delete(userId, reviewId);
            resp.setStatus(204);
        } catch (SecurityException e) {
            resp.setStatus(403);
        } catch (CartService.NotFoundException e) {
            resp.setStatus(404);
        } catch (IllegalArgumentException e) {
            resp.setStatus(400);
        }
    }

    private String getUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session == null) ? null : (String) session.getAttribute("userId");
    }
}