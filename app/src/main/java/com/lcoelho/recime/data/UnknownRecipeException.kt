package com.lcoelho.recime.data

/**
 * The repository's answer for an id the backend does not know. The UI shows "not
 * found" for it instead of a retry, without depending on the API's own exception.
 */
class UnknownRecipeException(id: String, cause: Throwable? = null) :
    Exception("Unknown recipe: $id", cause)
