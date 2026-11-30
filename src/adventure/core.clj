;; ---- Initialization ---- ;;
(ns adventure.core
  (:require [clojure.string :as str]
            [clojure.core.match :refer [match]]))

;; The world - generated with Claude Code
;; Mansion theme
(def init-rooms
  "Initializes all of the rooms of the mansion for the game."
  {;; North row
   :study {:title "in the study"
           :desc "A heavy oak desk is buried under papers beside a single brass lamp. The window overlooks dark gardens."
           :dir {:east :nursery
                 :south :library}
           :contents #{:gold}}

   :nursery {:title "in the nursery"
             :desc "A rocking horse sits in the corner, its glass eyes fixed on the door. Faded wallpaper shows rows of toy soldiers marching forever."
             :dir {:west :study
                   :east :master-bedroom
                   :south :billiard-room}
             :contents #{:chest :stick}}

   :master-bedroom {:title "in the master bedroom"
                    :desc "A canopy bed draped in faded velvet dominates the room. The wardrobe door creaks open a crack, as if someone just stepped out."
                    :dir {:west :nursery
                          :east :bathroom
                          :south :ballroom}
                    :contents #{:chest}}

   :bathroom {:title "in the bathroom"
              :desc "A claw-footed tub sits beneath a dripping tap. Water plinks steadily into a stained porcelain basin."
              :dir {:west :master-bedroom
                    :east :guest-bedroom
                    :south :portrait-gallery}
              :contents #{:rock}}

   :guest-bedroom {:title "in the guest bedroom"
                   :desc "A narrow bed has been made up neatly, as though a visitor is expected tonight. A cracked mirror reflects your face back at you in pieces."
                   :dir {:west :bathroom
                         :south :conservatory}
                   :contents #{:chest :rock}}

   ;; Middle row
   :library {:title "in the library"
             :desc "Floor-to-ceiling bookshelves surround a reading table buried in dust. The air smells of old paper and candle wax."
             :dir {:north :study
                   :east :billiard-room
                   :south :wine-cellar}
             :contents #{:chest}}

   :billiard-room {:title "in the billiard room"
                   :desc "A green felt table sits under a low lamp, its balls racked for a game that never finished. Cues lean against the paneled walls."
                   :dir {:west :library
                         :east :ballroom
                         :north :nursery
                         :south :boiler-room}
                   :contents #{:chest :diamond}}

   :ballroom {:title "in the ballroom"
              :desc "A vast dance floor gleams beneath a dead crystal chandelier. A suit of armor stands at attention, a sword gripped in its metal hand."
              :dir {:west :billiard-room
                    :east :portrait-gallery
                    :north :master-bedroom
                    :south :great-hall}
              :contents #{:chest :sword}}

   :portrait-gallery {:title "in the portrait gallery"
                      :desc "Rows of framed portraits line both walls, and every pair of painted eyes seems to follow you. A brass plaque reads: The family never forgets."
                      :dir {:west :ballroom
                            :north :bathroom
                            :east :conservatory
                            :south :dining-room}
                      :contents #{:gold}}

   :conservatory {:title "in the conservatory"
                  :desc "Glass panes overhead are cracked and filmed with grime. Dead ferns sprawl between iron planters, and something glints in the soil of one of them."
                  :dir {:north :guest-bedroom
                        :west :portrait-gallery
                        :south :kitchen}
                  :contents #{:diamond :stick}}

   ;; Lower row
   :wine-cellar {:title "in the wine cellar"
                 :desc "Racks of dusty bottles stretch into the dark. The stone floor is cold, and the air tastes of damp earth."
                 :dir {:north :library
                       :east :boiler-room
                       :south :secret-vault}
                 :contents #{:chest}}

   :boiler-room {:title "in the boiler room"
                 :desc "An enormous iron boiler hisses and rattles in the corner, throwing heat in waves. Pipes run across the ceiling in every direction."
                 :dir {:west :wine-cellar
                       :east :great-hall
                       :north :billiard-room
                       :south :coal-cellar}
                 :contents #{:chest :sword}}

   :great-hall {:title "in the great hall"
             :desc "A vaulted ceiling rises high overhead, and a cold stone fireplace is big enough to stand inside. Moth-eaten drapes hang from tall windows, and dust sheets lie scattered across the floor like fallen snow."
             :dir {:south :entrance-hall
                   :north :ballroom
                   :east :dining-room
                   :west :boiler-room}
             :contents #{:rock}}

   :dining-room {:title "in the dining room"
                 :desc "A long mahogany table is set for a feast that ended decades ago. Tarnished silver sits untouched, and the candles have burned down to nothing."
                 :dir {:west :great-hall
                       :east :kitchen
                       :north :portrait-gallery
                       :south :pantry}
                 :contents #{:stick}}

   :kitchen {:title "in the kitchen"
             :desc "Copper pots hang above a cold iron stove. Something spilled across the floor long ago and dried into a dark crust."
             :dir {:north :conservatory
                   :west :dining-room
                   :south :laundry-room}
             :contents #{:stick}}

   ;; South row
   :secret-vault {:title "in the secret vault"
                  :desc "Reached through a shelf in the coal cellar, this iron-banded room holds gleaming treasures in dusty display cases."
                  :dir {:north :wine-cellar
                        :east :coal-cellar}
                  :contents #{:gold :diamond}}

   :coal-cellar {:title "in the coal cellar"
                 :desc "Mounds of coal fill most of the room, black dust coating every surface. The walls are cracked and sweating."
                 :dir {:north :boiler-room
                       :west :secret-vault
                       :east :entrance-hall}
                 :contents #{:rock}}

   :entrance-hall {:title "in the entrance hall"
                   :desc "Black-and-white marble tiles stretch beneath a dusty chandelier. Stern ancestors in oil paintings watch from the walls, and a cold draft seeps in from somewhere you cannot see."
                   :dir {:north :great-hall
                         :east :pantry
                         :west :coal-cellar}
                   :contents #{:chest}}

   :pantry {:title "in the pantry"
            :desc "Shelves of dusty jars line the walls, nearly all of them empty. A cold draft drifts from a narrow doorway in the corner."
            :dir {:north :dining-room
                  :west :entrance-hall
                  :east :laundry-room}
            :contents #{:gold}}

   :laundry-room {:title "in the laundry room"
                  :desc "A huge wooden mangle stands against the wall beside a cold copper tub. Sheets hang motionless on a line strung across the ceiling."
                  :dir {:north :kitchen
                        :west :pantry}
                  :contents #{:chest}}})

(def init-items
  "Initializes all the possible items for the game."
  ;; Items
  {:chest {:desc "This is a chest. It could have treasure inside (66.66% chance)... or be a mimic and kill you (33.33% chance)."
           :name "a chest"
           :stashable false} 
   :rock {:desc "This is a rock. Doesn't do much. Craft a stick and a rock together into a hammer!"
          :name "a rock"
          :stashable false}
   :stick {:desc "This is a stick. Pretty sturdy. Craft a stick and a rock together into a hammer!"
           :name "a stick"
           :stashable false}
   :hammer {:desc "This is a hammer. Can pack a punch! Crafted from a stick and a rock. Protects you from ONE chest mimic attack, then breaks."
            :name "a hammer"
            :stashable false}
   ;; Treasures
   :gold {:desc "This is a gold bar. It's very shiny and valuable! Stashable!"
          :name "a gold bar"
          :stashable true}
   :diamond {:desc "This a diamond. Extremely valuable. Stashable!"
          :name "a diamond"
          :stashable true}
   :sword {:desc "A shiny sword, made out of the finest metals. Looks pretty fragile. Protects you from ONE chest mimic attack, then breaks. Stashable!"
           :name "a sword"
           :stashable true}
   })

(def init-adventurer
  "Initializes the adventurer for the game."
  {:location :entrance-hall
   :inventory #{}
   :treasure 0
   :tick 0
   :seen #{}})

(def init-state
  "Initializes the state for the game."
  {:rooms init-rooms
   :items init-items
   :adventurer init-adventurer})

;; ---- Parsing ---- ;;
(defn canonicalize
  "Turn an input line into a vector of keywords.
  \"Go North!\" => [:go :north]"
  [input]
  (->> (str/split (str/lower-case input) #"[^a-z0-9]+")
       (remove str/blank?)
       (mapv keyword)))

;; ---- Status Updates ---- ;;
(defn win 
  "Tells the adventurer they won and ends the game."
  [state]
  (let [tick (get-in state [:adventurer :tick])] 
    (println "You won! You stashed 10 treasures and escaped from the mansion successfully with your loot. Good job! You finished the adventure in"tick"moves."))
  (assoc state :done true))

(defn game_over 
  "Tells the adventurer they lost and ends the game."
  [state]
  (let [treasure (get-in state [:adventurer :treasure])] 
    (println "Game over! You stashed" treasure "treasure(s). Better luck next time!"))
  (assoc state :done true))

(defn quit
  "Quits the game."
  [state]
  (let [tick (get-in state [:adventurer :tick])
        treasure (get-in state [:adventurer :treasure])]
    (println "You left the mansion early. You stashed" treasure "treasures(s) in" tick "moves, but you didn't get to 10 treasures. Better luck next time!"))
  (assoc state :done true))

(defn status
  "Say where the adventurer is. Give the long description on the first visit."
  [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])
        tick (get-in state [:adventurer :tick])]
    (println "--MOVE"tick"--")
    (print (str "You are " (:title room) "."))
    (when-not (contains? (get-in state [:adventurer :seen]) location)
      (print (str " " (:desc room))))
    (println)
    (update-in state [:adventurer :seen] conj location)))

;; ---- Actions ---- ;;
(defn go
  "Move in direction dir, if there is an exit that way."
  [state dir]
  (let [location (get-in state [:adventurer :location])
        dest (get-in state [:rooms location :dir dir])]
    (if (nil? dest)
      (do (println "You can't go that way.")
          state)
      (assoc-in state [:adventurer :location] dest))))

(defn look
  "View the long description of the adventurer's current room."
  [state]
  (let [location (get-in state [:adventurer :location])
        room (get-in state [:rooms location])]
    (println (str "You look around the room. " (:desc room)))
    (if (zero? (count (:contents room)))
      (println "There's nothing in this room.")
      (println "-- LOOT --"))
    (doseq [item (:contents room)]
      (println ">" (get-in state [:items item :name])))
    state))

(defn examine
  "Examine an item in a adventurer's inventory"
  [state, item]
  (let [inventory (get-in state [:adventurer :inventory])]
    (if (contains? inventory item)
      (println (get-in state [:items item :desc]))
      (println "You don't have that item in your inventory."))
    state))

(defn take-item
  "Take an item from a room, if it exists"
  [state, item]
  (let [inventory (get-in state [:adventurer :inventory])
        location (get-in state [:adventurer :location])
        contents (get-in state [:rooms location :contents])]
    (if (contains? inventory item)
      (do (println "You already have that. Stash or drop the item from your inventory!") 
          state)
      (if (contains? contents item)
        (do (println "You took the" (name item))
            (-> state
                (update-in [:rooms location :contents] disj item)
                (update-in [:adventurer :inventory] conj item))) 
        (do (println "That item isn't in the room.") 
            state)))))

(defn drop-item
  "Drop an item from your inventory, if it exists"
  [state, item]
  (let [inventory (get-in state [:adventurer :inventory])
        location (get-in state [:adventurer :location])
        contents (get-in state [:rooms location :contents])]
    (if (contains? inventory item)
      (if (contains? contents item)
        (do (println  "This room already has that item.")
            state)
        (do (println "You dropped the" (name item))
            (-> state
                (update-in [:rooms location :contents] conj item)
                (update-in [:adventurer :inventory] disj item))))
      (do (println "That item isn't in your inventory!")
          state))))

(defn stash-item
  "Stash an item from your inventory, if it exists and is stashable. The player needs to stash 10 treasures to win."
  [state, item]
  (let [inventory (get-in state [:adventurer :inventory])
        treasure (get-in state [:adventurer :treasure])
        stashable (get-in state [:items item :stashable])]
    (if (and (contains? inventory item) stashable)
      (do (println "You stashed the"(name item)"! You need to stash" (- 9 treasure) "more treasure(s) to win.")
          (-> state
              (update-in [:adventurer :treasure] inc)
              (update-in [:adventurer :inventory] disj item))) 
      (do (println "That item either isn't in your inventory or is worthless.") 
          state))))

(defn craft-hammer
  "Craft a hammer if the user has the required materials and doesn't already have a hammer."
  [state]
  (let [inventory (get-in state [:adventurer :inventory])]
    (if (contains? inventory :hammer)
      (do (println "You already have a hammer.") state)
      (if (and (contains? inventory :stick) (contains? inventory :rock))
        (do (println "Crated a hammer!")
            (-> state
                (update-in [:adventurer :inventory] disj :stick)
                (update-in [:adventurer :inventory] disj :rock)
                (update-in [:adventurer :inventory] conj :hammer))) 
        (do (println "You don't have the materials to craft a hammer.")
            state)))))

(defn mimic-attack
  "A mimic attacks the adventurer. Kills the adventurer unless they have a sword or hammer to counter the attack."
  [state]
  (println "The chest was a mimic! It attacks you.")
  (let [inventory (get-in state [:adventurer :inventory])]
    (if (contains? inventory :hammer)
      (do (println "You blocked the attack with your hammer and killed the mimic! The hammer broke though.") 
          (-> state (update-in [:adventurer :inventory] disj :hammer)))
      (if (contains? inventory :sword)
        (do (println "You blocked the attack with your sword and killed the mimic! The sword broke though.")
            (-> state (update-in [:adventurer :inventory] disj :sword))) 
        (do (println "You couldn't block the attack! The mimic kills you.")
            (game_over state))))))

(defn open-chest
  "Opens a chest from the adventurer's inventory if there aren't any stashables in their inventory"
  [state]
  (let [inventory (get-in state [:adventurer :inventory])]
    (if (contains? inventory :chest)
      (if (or (contains? inventory :gold) (contains? inventory :diamond))
        (do (println "Stash your gold and diamonds before opening a chest!") 
            state)
        (do (println "You open the chest.")
            (let [roll (rand-int 3)
                  new-state (cond
                              (<= roll 0) ;; 33% chance for a mimic ([0, 3])
                              (mimic-attack state)
                              (>= roll 2) ;; 33% chance for a gold bar ([7, 9])
                              (do (println "You found a gold bar! You put it in your inventory.") 
                                  (update-in state [:adventurer :inventory] conj :gold))
                              :else
                              (do (println "You found a diamond! You put it in your inventory.") ;; 33% chance for a diamond ([4, 6])
                                  (update-in state [:adventurer :inventory] conj :diamond)))]
              (update-in new-state [:adventurer :inventory] disj :chest))))
      (do (println "You don't have a chest in your inventory!") 
          state))))

(defn view-inventory
  "View the adventurer's current inventory."
  [state] 
  (let [inventory (get-in state [:adventurer :inventory])]
    (if (zero? (count inventory))
     (println "Your inventory is empty.") 
      (println "-- INVENTORY --"))
   (doseq [item inventory]
      (println ">" (get-in state [:items item :name])))) 
  state)

(defn view-treasure-count
  [state]
  (let [treasure (get-in state [:adventurer :treasure])] 
    (println "You have" treasure "treasure(s) stashed. Remember, you need to stash 10 to win!"))
  state)

;; ---- Dispatch ---- ;;
(defn respond
  "Given a state and a canonicalized command, carry it out and return the new state."
  [state command]
  (match command
    ;; Movement
    [:north]       (go state :north)
    [:go :north]   (go state :north)
    [:left]       (go state :north)
    [:go :left]   (go state :north)
    [:south]       (go state :south)
    [:go :south]   (go state :south)
    [:down]       (go state :south)
    [:go :down]   (go state :south)
    [:west]       (go state :west)
    [:go :west]   (go state :west)
    [:left]       (go state :west)
    [:go :left]   (go state :west)
    [:east]       (go state :east)
    [:go :east]   (go state :east)
    [:right]       (go state :east)
    [:go :right]   (go state :east)

    ;; Inventory 
    [:inventory] (view-inventory state)
    [_ :inventory] (view-inventory state)
    [:treasure] (view-treasure-count state)
    [_ :treasure] (view-treasure-count state)

    ;; Inspect
    [:look] (look state)
    [:look :around] (look state)
    [:examine :chest] (examine state :chest)
    [:examine :gold] (examine state :gold)
    [:examine :gold :bar] (examine state :gold)
    [:examine :rock] (examine state :rock)
    [:examine :sword] (examine state :sword)
    [:examine :hammer] (examine state :hammer)
    [:examine :stick] (examine state :stick)
    [:examine :diamond] (examine state :diamond)
    [:examine _ :chest] (examine state :chest)
    [:examine _ :gold] (examine state :gold)
    [:examine _ :gold :bar] (examine state :gold)
    [:examine _ :rock] (examine state :rock)
    [:examine _ :sword] (examine state :sword)
    [:examine _ :hammer] (examine state :hammer)
    [:examine _ :stick] (examine state :stick)
    [:examine _ :diamond] (examine state :diamond)
    [:examine _] (examine state nil)

    ;; Take
    [:take :chest] (take-item state :chest)
    [:take :gold] (take-item state :gold)
    [:take :gold :bar] (take-item state :gold)
    [:take :rock] (take-item state :rock)
    [:take :sword] (take-item state :sword)
    [:take :hammer] (take-item state :hammer)
    [:take :stick] (take-item state :stick)
    [:take :diamond] (take-item state :diamond)
    [:take _ :chest] (take-item state :chest)
    [:take _ :gold] (take-item state :gold)
    [:take _ :gold :bar] (take-item state :gold)
    [:take _ :rock] (take-item state :rock)
    [:take _ :sword] (take-item state :sword)
    [:take _ :hammer] (take-item state :hammer)
    [:take _ :stick] (take-item state :stick)
    [:take _ :diamond] (take-item state :diamond)
    [:take _] (take-item state nil)

    ;; Drop
    [:drop :chest] (drop-item state :chest)
    [:drop :gold] (drop-item state :gold)
    [:drop :gold :bar] (drop-item state :gold)
    [:drop :rock] (drop-item state :rock)
    [:drop :sword] (drop-item state :sword)
    [:drop :hammer] (drop-item state :hammer)
    [:drop :stick] (drop-item state :stick)
    [:drop :diamond] (drop-item state :diamond)
    [:drop _ :chest] (drop-item state :chest)
    [:drop _ :gold] (drop-item state :gold)
    [:drop _ :gold :bar] (drop-item state :gold)
    [:drop _ :rock] (drop-item state :rock)
    [:drop _ :sword] (drop-item state :sword)
    [:drop _ :hammer] (drop-item state :hammer)
    [:drop _ :stick] (drop-item state :stick)
    [:drop _ :diamond] (drop-item state :diamond)
    [:drop _] (drop-item state nil)

    ;; Stash
    [:stash :gold] (stash-item state :gold)
    [:stash :gold :bar] (stash-item state :gold)
    [:stash :diamond] (stash-item state :diamond)
    [:stash :sword] (stash-item state :sword)
    [:stash _ :gold] (stash-item state :gold)
    [:stash _ :gold :bar] (stash-item state :gold)
    [:stash _ :diamond] (stash-item state :diamond)
    [:stash _ :sword] (stash-item state :sword)
    [:stash _] (stash-item state nil)

    ;; Open Chests
    [:open :chest] (open-chest state)
    [:open _ :chest] (open-chest state)

    ;; Crafting
    [:craft :hammer] (craft-hammer, state)
    [:make :hammer] (craft-hammer, state)
    [:craft _ :hammer] (craft-hammer, state)
    [:make _ :hammer] (craft-hammer, state)

    ;; Quit
    [:quit]        (quit state)
    [:leave]        (quit state)
    
    ;; Unknown
    :else          (do (println "I don't understand.") state)))

;; ---- Main Loop ---- ;;
(defn -main
  "Initialize the adventure.  Run with `clojure -M:run`."
  [& args]
  (println "Welcome, adventurer! You are looting a mysterious mansion. Explore, uncover the mysteries, and stash 10 treasures to win! Be cautious of chest mimics! Good luck.")
  (loop [state init-state]
    (let [state (status state) 
          _ (println "What do you want to do?")
          _ (print "> ")
          _ (flush)
          line (read-line)]
      (if (nil? line) ; end of input (Ctrl+D)
        (quit state)
        (let [new-state (respond state (canonicalize line))
              treasure  (get-in new-state [:adventurer :treasure])]
          (cond
            (>= treasure 10)
            (win state)

            (not (:done new-state))
            (recur (update-in new-state [:adventurer :tick] inc))))))))