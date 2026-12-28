package org.example.ecommerce.Service;

import org.example.ecommerce.Model.Merchant;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class MerchantService {

    private final ArrayList<Merchant> merchants = new ArrayList<>();

    public ArrayList<Merchant> getMerchants() {
        return merchants;
    }

    // false -> id already exists
    public boolean addMerchant(Merchant merchant) {
        if (getMerchantById(merchant.getId()) != null) {
            return false;
        }
        merchants.add(merchant);
        return true;
    }

    public boolean updateMerchant(String id, Merchant merchant) {
        for (int i = 0; i < merchants.size(); i++) {
            if (merchants.get(i).getId().equalsIgnoreCase(id)) {
                merchants.set(i, merchant);
                return true;
            }
        }
        return false;
    }

    public boolean deleteMerchant(String id) {
        for (int i = 0; i < merchants.size(); i++) {
            if (merchants.get(i).getId().equalsIgnoreCase(id)) {
                merchants.remove(i);
                return true;
            }
        }
        return false;
    }

    // used by MerchantStockService and UserService to check that the merchant exists
    public Merchant getMerchantById(String id) {
        for (Merchant merchant : merchants) {
            if (merchant.getId().equalsIgnoreCase(id)) {
                return merchant;
            }
        }
        return null;
    }
}
