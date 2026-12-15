package org.example.supportassistantspringai.proxy;


public final class CategoryDefinitions {

	public static final String TEXT = """
			BILLING: charges, payments, invoices, refunds, and payment methods; for example a duplicate or unexpected charge.
			TECHNICAL: the product does not work as expected; for example errors, crashes, slow pages, or a broken feature.
			ACCOUNT: access to and management of the customer's account; for example signing in, a locked or disabled
			account, passwords, two-factor authentication, profile details, or closing the account.
			SUBSCRIPTION: the plan itself; for example starting, upgrading, downgrading, renewing, pausing, or cancelling
			a subscription, or what a plan includes.
			OTHER: anything that fits none of the categories above, including requests unrelated to customer support.
			When a request touches several categories, choose the category of the main problem the customer needs solved:
			- Being unable to sign in or a locked account is ACCOUNT, even if an error message is shown.
			- Errors that occur after signing in are TECHNICAL.
			- A question about money already charged or owed, including a refund for a subscription, is BILLING.
			- A request to change or cancel the plan is SUBSCRIPTION, even if the price is mentioned.
			- Use OTHER only when no other category fits.
			""";

	private CategoryDefinitions() {
	}
}
