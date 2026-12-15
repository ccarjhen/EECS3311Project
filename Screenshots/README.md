# AI Grocery Companion Agent — Screenshot Index

This document indexes the GUI screenshots by feature and screenshot ID. Select an ID to open the corresponding image. All amounts are Canadian-dollar estimates shown in the captured examples. These screenshots illustrate the standalone graphical interface, not additional official KUMA evaluations. Before/after pairs document the displayed states; different feature demonstrations may use different plans.

## Screenshot overview

| Category | IDs | Images |
| --- | --- | ---: |
| Main application views | HV | 5 |
| Shopping plan | PL | 11 |
| Product search | PR | 6 |
| Checklist | CL | 11 |
| User preferences | UP | 8 |
| **Total** | | **41** |

## Main application views

| ID | Name | Description |
| --- | --- | --- |
| [HV01](HV01_HomeView.jpg) | Home View | Home screen with the shopping request, budget field and Generate Plan button. |
| [HV02](HV02_PlanView.jpg) | Shopping Plan View | Initial empty shopping plan with a total of CAD $0.00, a budget indicator and product management controls. |
| [HV03](HV03_ProductSearchView.jpg) | Product Search View | Product search interface with recent searches, product name input, sorting and a results table. |
| [HV04](HV04_UserPrefView.jpg) | User Preferences View | Interface for managing preferred stores, brands, allergies and dietary restrictions. |
| [HV05](HV05_ChecklistView.jpg) | Checklist View | Initial checklist screen with saved checklists, purchase progress and item editing controls. |

## Shopping plan

| ID | Name | Description |
| --- | --- | --- |
| [PL01](plan/PL01_HomeView.jpg) | Home View – Initial Plan | Home screen used to enter a shopping request and budget. The intended example is “Breakfast for 2 people” with a CAD $50.00 budget; this capture shows empty inputs with placeholders rather than the submitted request. |
| [PL02](plan/PL02_ShoppingPlanView.jpg) | Shopping Plan View – Generated Plan | Generated breakfast plan containing milk, bread, eggs and cereal. Estimated total: CAD $31.50 against a $50.00 budget. |
| [PL03_1](plan/PL03_1_Optimization_Cheapest.jpg) | Optimization: Cheapest | Default Cheapest strategy selects low-cost available products across stores. Estimated total: CAD $31.50. |
| [PL03_2](plan/PL03_2_Optimization_FewestStore.jpg) | Optimization: Fewest Stores | Fewest Stores strategy reduces the number of retailers from three to two (Walmart and No Frills). Estimated total: CAD $33.68. |
| [PL03_3](plan/PL03_3_Optimization_OneStore.jpg) | Optimization: One Store | One Store strategy selects Walmart. Bread is unassigned and excluded from the price; the displayed CAD $30.08 is a partial subtotal, not the cost of a complete plan. |
| [PL04_1](plan/PL04_1_FindAlternative_Before.jpg) | Find Alternative: Before | Milk is selected in the current plan; its original Metro listing costs CAD $11.98 for the displayed quantity. Plan total: $31.50. |
| [PL04_2](plan/PL04_2_FindAlternative_After.jpg) | Find Alternative: After | The selected milk is replaced by a Walmart alternative priced at CAD $14.16 for the displayed quantity. The plan total updates to $33.68. |
| [PL05_1](plan/PL05_1_RemoveProduct_Before.jpg) | Remove Product: Before | Bread is selected for removal from a plan with an estimated total of CAD $25.88. |
| [PL05_2](plan/PL05_2_RemoveProduct_After.jpg) | Remove Product: After | Bread is removed, leaving milk, eggs and cereal. The estimated total decreases to CAD $20.92. |
| [PL06_1](plan/PL06_1_RestorePlan_Before.jpg) | Restore Plan: Before | The current plan contains bread, eggs and cereal and has an estimated total of CAD $15.58. Refresh Plan is highlighted. |
| [PL06_2](plan/PL06_2_RestorePlan_After.jpg) | Restore Plan: After | After Refresh Plan, the four-item plan contains bread, milk, eggs and cereal again. The estimated total is CAD $25.88. |

## Product search

| ID | Name | Description |
| --- | --- | --- |
| [PR01](products/PR01_SearchProduct.jpg) | Search Product | Searching for Canola Oil returns three product listings from multiple retailers, with package sizes, prices, unit prices and source links. |
| [PR02_1](products/PR02_1_RecProdSearch.jpg) | Recent Product Searches | Recent-search tabs allow switching between individual searches. The Canola Oil tab displays its three results. |
| [PR02_2](products/PR02_2_RecProdSearch_AllTab.jpg) | Recent Product Searches: All Tab | The All tab displays six combined results from the Canola Oil and Vegetable Oil searches. |
| [PR02_3](products/PR02_3_RecProdSearch_RemoveSearch.jpg) | Recent Product Searches: Remove Search | The Canola Oil search is removed from the recent-search tabs, leaving the Vegetable Oil search and its three results. |
| [PR03_1](products/PR03_1_AddProdToPlan_Before.jpg) | Add Product to Plan: Before | A Vegetable Oil, Value Pack listing from Food Basics (CAD $8.99) is selected from the search results for addition to the current plan. |
| [PR03_2](products/PR03_2_AddProdToPlan_After.jpg) | Add Product to Plan: After | The selected Food Basics vegetable oil appears in the current shopping plan. The total is CAD $21.37, with a $1.37 over-budget warning against a $20.00 budget. |

## Checklist

| ID | Name | Description |
| --- | --- | --- |
| [CL01_1](checklist/CL01_1_PlanToChecklist_PlanView.jpg) | Plan to Checklist: Plan View | The current shopping plan contains milk, eggs, bread and vegetable oil, with an estimated total of CAD $21.37. |
| [CL01_2](checklist/CL01_2_PlanToChecklist_ChecklistView.jpg) | Plan to Checklist: Checklist View | The checklist reflects the same four shopping plan items and estimated total of CAD $21.37, with none marked as purchased. |
| [CL02](checklist/CL02_MarkItem.jpg) | Mark Item | Milk is marked as purchased. The progress indicator updates to one of four items purchased (25%). |
| [CL03_1](checklist/CL03_1_AddItem_Before.jpg) | Add Item: Before | Cereal is entered as a grocery item with a quantity of two before selecting Add Item. |
| [CL03_2](checklist/CL03_2_AddItem_After.jpg) | Add Item: After | Cereal ×2 appears in the checklist as an unassigned product. The checklist now contains five entries; its priced total remains CAD $21.37. |
| [CL04_1](checklist/CL04_1_ChangeQty_Before.jpg) | Change Quantity: Before | Bread is selected with an existing quantity of one. A new quantity of five is entered before selecting Change Quantity. |
| [CL04_2](checklist/CL04_2_ChangeQty_After.jpg) | Change Quantity: After | Bread quantity changes to five and its displayed price increases to CAD $7.50. The checklist total updates from $21.37 to $27.37. |
| [CL05_1](checklist/CL05_1_RemoveItem_Before.jpg) | Remove Item: Before | The unassigned cereal entry (quantity two) is highlighted for removal from the checklist. |
| [CL05_2](checklist/CL05_2_RemoveItem_After.jpg) | Remove Item: After | Cereal is removed, leaving milk and vegetable oil. The total remains CAD $15.24 because the removed entry had no assigned price. |
| [CL06_1](checklist/CL06_1_SaveChecklist_Before.jpg) | Save Checklist: Before | Selecting Save Checklist opens a naming dialog with the example name SampleChecklist1. |
| [CL06_2](checklist/CL06_2_SaveChecklist_After.jpg) | Save Checklist: After | SampleChecklist1 appears in the Saved Checklists section. The saved view shows the two items and an estimated total of CAD $15.24. |

## User preferences

| ID | Name | Description |
| --- | --- | --- |
| [UP01_1](userpref/UP01_1_UserPrefView.jpg) | User Preferences View – Upper Section | Shows controls for preferred stores, preferred brands, allergies and dietary restrictions. |
| [UP01_2](userpref/UP01_2_UserPrefView.jpg) | User Preferences View – Lower Section | Shows allergies, dietary restrictions, excluded items and the Save Preferences control. |
| [UP02](userpref/UP02_AddUserPref.jpg) | Add User Preference | Example preferences are added: Longo’s and Walmart as stores, Nestlé and No Name as brands, nuts as an allergy and vegetarian as a dietary restriction. |
| [UP03](userpref/UP03_RemoveUserPref.jpg) | Remove User Preference | Walmart is removed from the example preferred-store list, leaving Longo’s. |
| [UP04](userpref/UP04_SaveUserPref.jpg) | Save User Preference | The interface displays “Preferences saved successfully!” after saving the example preferences, including an excluded-item entry for dairy. |
| [UP05_1](userpref/UP05_1_UserPref_Application.jpg) | User Preferences: Application | A separate preference example highlights Walmart and Great Value among the configured stores and brands for a pie-shopping request. |
| [UP05_2](userpref/UP05_2_UserPref_Prompt.jpg) | User Preferences: Prompt | The request “I want to make a pie” is submitted with a CAD $40.00 budget; grocery item generation is in progress. |
| [UP05_3](userpref/UP05_3_UserPref_Result.jpg) | User Preferences: Result | The generated pie plan totals CAD $29.47 and includes Great Value pie crust and flour from Walmart, alongside products from other stores. This demonstrates preference-aligned selections in this example, not a guarantee of exclusive compliance. |

