package com.lenolium.kidfinanceapp.data.local

import android.content.Context

class UserPreferences(context: Context) {

    private val prefs =
        context.getSharedPreferences("kid_finance_prefs", Context.MODE_PRIVATE)

    fun saveChildData(
        childId: Int,
        name: String,
        age: Int,
        inviteCode: String
    ) {
        prefs.edit()
            .putString("role", "child")
            .putInt("child_id", childId)
            .putString("child_name", name)
            .putInt("child_age", age)
            .putString("invite_code", inviteCode)
            .apply()
    }

    fun saveSelectedCat(catId: Int) {
        prefs.edit().putInt("selected_cat_id", catId).apply()
    }

    fun getSelectedCat(): Int {
        return prefs.getInt("selected_cat_id", 1)
    }

    fun setCatHappy(isHappy: Boolean) {
        prefs.edit().putBoolean("cat_happy", isHappy).apply()
    }

    fun isCatHappy(): Boolean {
        return prefs.getBoolean("cat_happy", false)
    }

    fun saveAdvice(text: String) {
        val old = prefs.getString("advices", "") ?: ""
        val updated = if (old.isBlank()) text else "$text|||$old"
        prefs.edit().putString("advices", updated).apply()
    }

    fun getAdvices(): List<String> {
        val raw = prefs.getString("advices", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|||")
    }

    fun getRole(): String? = prefs.getString("role", null)
    fun getChildId(): Int = prefs.getInt("child_id", -1)
    fun getChildName(): String? = prefs.getString("child_name", null)
    fun getChildAge(): Int = prefs.getInt("child_age", -1)
    fun getInviteCode(): String? = prefs.getString("invite_code", null)

    fun isChildLoggedIn(): Boolean {
        return getRole() == "child" && getChildId() != -1
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    fun saveParentData(
        parentId: Int,
        name: String,
        familyRole: String
    ) {
        prefs.edit()
            .putString("role", "parent")
            .putInt("parent_id", parentId)
            .putString("parent_name", name)
            .putString("parent_family_role", familyRole)
            .apply()
    }

    fun getParentId(): Int {
        return prefs.getInt("parent_id", -1)
    }

    fun getParentName(): String? {
        return prefs.getString("parent_name", null)
    }

    fun getParentFamilyRole(): String? {
        return prefs.getString("parent_family_role", null)
    }

    fun isParentLoggedIn(): Boolean {
        return getRole() == "parent" && getParentId() != -1
    }
}