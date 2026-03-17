package com.example.expensetrackerapp.core.util

import androidx.annotation.DrawableRes
import com.example.expensetrackerapp.R

/**
 * Maps icon keys (stored in DB as strings) to drawable resource IDs.
 *
 * SETUP REQUIRED: Each R.drawable.ic_cat_* file must be downloaded as an
 * Android XML vector drawable from https://fonts.google.com/icons (Material Symbols).
 * The Material Symbols name for each key is listed in the resolve() comments.
 * Save each file to app/src/main/res/drawable/ as ic_cat_<key>.xml.
 *
 * See docs/TSD.md §5 for full rationale.
 */
object CategoryIconMap {

    /** Full list of available icon keys. Order determines display order in the category picker. */
    val ALL_CATEGORY_ICONS = listOf(
        // Default categories (indices 0–5 — must match AppDatabase seed order)
        "food", "transport", "shopping", "health", "entertainment", "others",
        // Food & Drink
        "coffee", "grocery", "dining", "drinks", "snacks", "fastfood", "delivery",
        // Home & Living
        "home", "rent", "utilities", "repairs", "cleaning", "laundry", "garden", "tools",
        // Transport
        "fuel", "parking", "transit", "bicycle", "taxi", "rideshare", "toll", "luggage",
        // Health & Wellness
        "medical", "pharmacy", "dentist", "eyewear", "fitness", "beauty", "haircut",
        // Finance
        "banking", "savings", "investment", "insurance", "taxes", "bills", "donation", "charity",
        // Lifestyle & Leisure
        "travel", "hotel", "vacation", "cinema", "concert", "streaming",
        "sports", "outdoor", "camping", "hobbies", "games", "music", "art", "photography",
        // Shopping & Personal
        "clothing", "fashion", "electronics", "books", "stationery", "gifts", "subscriptions",
        // Work & Education
        "work", "education",
        // Family
        "kids", "childcare", "baby", "toys", "pets"
    )

    /**
     * Resolves an icon key to its drawable resource ID.
     * Falls back to [R.drawable.ic_cat_others] for unrecognised keys.
     */
    @DrawableRes
    fun resolve(key: String): Int = when (key) {
        // Default 6
        "food"          -> R.drawable.ic_cat_food           // restaurant
        "transport"     -> R.drawable.ic_cat_transport      // directions_car
        "shopping"      -> R.drawable.ic_cat_shopping       // shopping_cart
        "health"        -> R.drawable.ic_cat_health         // health_and_safety
        "entertainment" -> R.drawable.ic_cat_entertainment  // movie
        "others"        -> R.drawable.ic_cat_others         // category
        // Food & Drink
        "coffee"        -> R.drawable.ic_cat_coffee         // local_cafe
        "grocery"       -> R.drawable.ic_cat_grocery        // local_grocery_store
        "dining"        -> R.drawable.ic_cat_dining         // restaurant_menu
        "drinks"        -> R.drawable.ic_cat_drinks         // local_bar
        "snacks"        -> R.drawable.ic_cat_snacks         // cookie
        "fastfood"      -> R.drawable.ic_cat_fastfood       // fastfood
        "delivery"      -> R.drawable.ic_cat_delivery       // delivery_dining
        // Home & Living
        "home"          -> R.drawable.ic_cat_home           // home
        "rent"          -> R.drawable.ic_cat_rent           // apartment
        "utilities"     -> R.drawable.ic_cat_utilities      // bolt
        "repairs"       -> R.drawable.ic_cat_repairs        // build
        "cleaning"      -> R.drawable.ic_cat_cleaning       // cleaning_services
        "laundry"       -> R.drawable.ic_cat_laundry        // local_laundry_service
        "garden"        -> R.drawable.ic_cat_garden         // yard
        "tools"         -> R.drawable.ic_cat_tools          // handyman
        // Transport
        "fuel"          -> R.drawable.ic_cat_fuel           // local_gas_station
        "parking"       -> R.drawable.ic_cat_parking        // local_parking
        "transit"       -> R.drawable.ic_cat_transit        // directions_bus
        "bicycle"       -> R.drawable.ic_cat_bicycle        // directions_bike
        "taxi"          -> R.drawable.ic_cat_taxi           // local_taxi
        "rideshare"     -> R.drawable.ic_cat_rideshare      // hail
        "toll"          -> R.drawable.ic_cat_toll           // toll
        "luggage"       -> R.drawable.ic_cat_luggage        // luggage
        // Health & Wellness
        "medical"       -> R.drawable.ic_cat_medical        // local_hospital
        "pharmacy"      -> R.drawable.ic_cat_pharmacy       // local_pharmacy
        "dentist"       -> R.drawable.ic_cat_dentist        // dentistry
        "eyewear"       -> R.drawable.ic_cat_eyewear        // eyeglasses
        "fitness"       -> R.drawable.ic_cat_fitness        // fitness_center
        "beauty"        -> R.drawable.ic_cat_beauty         // spa
        "haircut"       -> R.drawable.ic_cat_haircut        // content_cut
        // Finance
        "banking"       -> R.drawable.ic_cat_banking        // account_balance
        "savings"       -> R.drawable.ic_cat_savings        // savings
        "investment"    -> R.drawable.ic_cat_investment     // trending_up
        "insurance"     -> R.drawable.ic_cat_insurance      // shield
        "taxes"         -> R.drawable.ic_cat_taxes          // receipt_long
        "bills"         -> R.drawable.ic_cat_bills          // receipt
        "donation"      -> R.drawable.ic_cat_donation       // favorite
        "charity"       -> R.drawable.ic_cat_charity        // volunteer_activism
        // Lifestyle & Leisure
        "travel"        -> R.drawable.ic_cat_travel         // flight
        "hotel"         -> R.drawable.ic_cat_hotel          // hotel
        "vacation"      -> R.drawable.ic_cat_vacation       // beach_access
        "cinema"        -> R.drawable.ic_cat_cinema         // theaters
        "concert"       -> R.drawable.ic_cat_concert        // piano
        "streaming"     -> R.drawable.ic_cat_streaming      // smart_display
        "sports"        -> R.drawable.ic_cat_sports         // sports
        "outdoor"       -> R.drawable.ic_cat_outdoor        // nature
        "camping"       -> R.drawable.ic_cat_camping        // camping
        "hobbies"       -> R.drawable.ic_cat_hobbies        // interests
        "games"         -> R.drawable.ic_cat_games          // sports_esports
        "music"         -> R.drawable.ic_cat_music          // headphones
        "art"           -> R.drawable.ic_cat_art            // palette
        "photography"   -> R.drawable.ic_cat_photography    // camera_alt
        // Shopping & Personal
        "clothing"      -> R.drawable.ic_cat_clothing       // checkroom
        "fashion"       -> R.drawable.ic_cat_fashion        // style
        "electronics"   -> R.drawable.ic_cat_electronics    // devices
        "books"         -> R.drawable.ic_cat_books          // menu_book
        "stationery"    -> R.drawable.ic_cat_stationery     // edit_note
        "gifts"         -> R.drawable.ic_cat_gifts          // card_giftcard
        "subscriptions" -> R.drawable.ic_cat_subscriptions  // subscriptions
        // Work & Education
        "work"          -> R.drawable.ic_cat_work           // work
        "education"     -> R.drawable.ic_cat_education      // school
        // Family
        "kids"          -> R.drawable.ic_cat_kids           // child_care
        "childcare"     -> R.drawable.ic_cat_childcare      // child_friendly
        "baby"          -> R.drawable.ic_cat_baby           // stroller
        "toys"          -> R.drawable.ic_cat_toys           // toys
        "pets"          -> R.drawable.ic_cat_pets           // pets
        else            -> R.drawable.ic_cat_others
    }
}
