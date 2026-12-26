package sportshop.servlet.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import sportshop.dao.product.ProductDAO;
import sportshop.dto.cart.ReviewCreateRequest;
import sportshop.dto.cart.ReviewPageResponse;
import sportshop.dto.cart.ReviewUpdateRequest;
import sportshop.model.product.Product;
import sportshop.service.cart.CartService;
import sportshop.service.cart.ReviewService;

import java.io.IOException;

@WebServlet("/reviews")
public class ReviewServlet extends HttpServlet {
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String productId = request.getParameter("productId");
            ReviewPageResponse reviewPage = reviewService.list(productId);
            request.setAttribute("reviewPage", reviewPage);
            Product product = ProductDAO.findById(productId);
            if (product != null) {
                request.setAttribute("productName", product.getProductName());
            }
            request.getRequestDispatcher("/pages/reviews.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(400);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("customerId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String userId = (String)session.getAttribute("userId");
        String action = request.getParameter("action");
        String productId = request.getParameter("productId");

        try {
            if (action.equals("add")) {
                int rating = Integer.parseInt(request.getParameter("rating"));
                String comment = request.getParameter("comment");
                reviewService.add(userId,new ReviewCreateRequest(productId,rating,comment));
            } else if (action.equals("update")) {
                String reviewId = request.getParameter("reviewId");
                int rating = Integer.parseInt(request.getParameter("rating"));
                String comment = request.getParameter("comment");
                reviewService.update(userId,new ReviewUpdateRequest(reviewId,rating,comment));
            } else if (action.equals("delete")) {
                String reviewId = request.getParameter("reviewId");
                reviewService.delete(userId,reviewId);
            } else {
                throw new IllegalArgumentException("Action không hợp lệ");
            }

            response.sendRedirect(request.getContextPath() + "/reviews?productId=" + productId);
        } catch (CartService.NotFoundException e) {
            response.sendError(404);
        } catch (SecurityException e) {
            response.sendError(403);
        } catch (IllegalArgumentException e) {
            response.sendError(400);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(500);
        }
    }
}
