package tgpr.restaurant.controller;

import tgpr.framework.Controller;
import tgpr.restaurant.model.OrderItem;
import tgpr.restaurant.model.Security;
import tgpr.restaurant.view.EditCartView;

public class EditCartController extends Controller<EditCartView> {
    private final EditCartView view;
    private final OrderItem article;

    public EditCartController(OrderItem article) {
        this.article = article;
        view = new EditCartView(this, article);
    }

    public void increase() {
        Security.currentCart().setQuantity(article, Security.currentCart().getQuantity(article) +1);
    }
    public void decrease(){
        if (Security.currentCart().getQuantity(article) == 1)
            Security.currentCart().removeItem(article);
        else
            Security.currentCart().setQuantity(article, Security.currentCart().getQuantity(article) -1);
    }
    public void removeItem(){
        Security.currentCart().removeItem(article);
    }
    
    public void back(){
        view.close();
    }
    @Override
    public EditCartView getView() {
        return view;
    }
}
