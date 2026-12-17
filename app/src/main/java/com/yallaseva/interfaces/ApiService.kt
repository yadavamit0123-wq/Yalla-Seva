package com.yallaseva.interfaces

import com.yallaseva.models_api.agora.add_to_chat.req.AddToChatReq
import com.yallaseva.models_api.agora.add_to_chat.res.AddToChatRes
import com.yallaseva.models_api.agora.chat_users_list.res.ChatUsersListRes
import com.yallaseva.models_api.agora.gen_agora_token.req.GenAgoraTokenReq
import com.yallaseva.models_api.agora.gen_agora_token.res.GenAgoraTokenRes
import com.yallaseva.models_api.auth.change.email.req.ChangeEmailReq
import com.yallaseva.models_api.auth.change.email.res.ChangeEmailRes
import com.yallaseva.models_api.auth.change.phone.req.ChangePhoneReq
import com.yallaseva.models_api.auth.change.phone.res.ChangePhoneRes
import com.yallaseva.models_api.auth.change.verify_email.req.VerifyEmailReq
import com.yallaseva.models_api.auth.change.verify_email.res.VerifyEmailRes
import com.yallaseva.models_api.auth.change.verify_phone.req.VerifyPhoneReq
import com.yallaseva.models_api.auth.change.verify_phone.res.VerifyPhoneRes
import com.yallaseva.models_api.auth.credentials.res.GetCredentialsRes
import com.yallaseva.models_api.auth.edit_profile.req.EditProfileReq
import com.yallaseva.models_api.auth.edit_profile.res.EditProfileRes
import com.yallaseva.models_api.auth.help_support.req.HelpSupportReq
import com.yallaseva.models_api.auth.help_support.res.HelpSupportRes
import com.yallaseva.models_api.auth.login.req.LoginReq
import com.yallaseva.models_api.auth.login.res.LoginRes
import com.yallaseva.models_api.auth.logout.res.LogoutRes
import com.yallaseva.models_api.auth.pincode.res.PincodeAddressRes
import com.yallaseva.models_api.auth.profile.res.ProfileRes
import com.yallaseva.models_api.auth.set_profile.req.SetProfileReq
import com.yallaseva.models_api.auth.set_profile.res.SetProfileRes
import com.yallaseva.models_api.auth.social_login.google.req.GoogleLoginReq
import com.yallaseva.models_api.auth.social_login.google.res.GoogleLoginRes
import com.yallaseva.models_api.auth.update_device_token.req.UpdateDeviceTokenReq
import com.yallaseva.models_api.auth.update_device_token.res.UpdateDeviceTokenRes
import com.yallaseva.models_api.auth.verify_otp.res.OtpRes
import com.yallaseva.models_api.bookings.all_bookings.res.AllBookingRes
import com.yallaseva.models_api.bookings.booking_detail.res.BookingDetailRes
import com.yallaseva.models_api.bookings.capture_payment.req.CapturePaymentReq
import com.yallaseva.models_api.bookings.capture_payment.res.CapturePaymentRes
import com.yallaseva.models_api.bookings.change_status.req.ChangeBookingStatusReq
import com.yallaseva.models_api.bookings.change_status.res.ChangeBookingStatusRes
import com.yallaseva.models_api.bookings.create_booking.req.CreateBookingReq
import com.yallaseva.models_api.bookings.create_booking.res.CreateBookingRes
import com.yallaseva.models_api.bookings.create_order.req.CreateOrderReq
import com.yallaseva.models_api.bookings.create_order.res.CreateOrderRes
import com.yallaseva.models_api.wallet.PayBookingReq
import com.yallaseva.models_api.wallet.PayBookingRes
import com.yallaseva.models_api.wallet.RechargeConfirmReq
import com.yallaseva.models_api.wallet.RechargeOrderReq
import com.yallaseva.models_api.wallet.RechargeOrderRes
import com.yallaseva.models_api.wallet.WalletRes
import com.yallaseva.models_api.search.ProviderConnectReq
import com.yallaseva.models_api.search.ProviderConnectRes
import com.yallaseva.models_api.search.ProviderSearchReq
import com.yallaseva.models_api.search.ProviderSearchRes
import com.yallaseva.models_api.search.ProviderSearchSettingRes
import com.yallaseva.models_api.search.SearchHistoryRes
import com.yallaseva.models_api.bookings.order_details.res.OrderDetailsRes
import com.yallaseva.models_api.bookings.verify_pin.res.VerifyPinRes
import com.yallaseva.models_api.listing.all_category.res.AllCategoryRes
import com.yallaseva.models_api.listing.all_notification.res.AllNotificationRes
import com.yallaseva.models_api.listing.all_providers.res.AllProviderRes
import com.yallaseva.models_api.listing.all_reviews.res.AllReviewRes
import com.yallaseva.models_api.listing.cms.res.CmsRes
import com.yallaseva.models_api.listing.home_page.res.HomeItemRes
import com.yallaseva.models_api.listing.provider_details.res.ProviderDetailRes
import com.yallaseva.models_api.listing.read_notification.res.ReadNotificationRes
import com.yallaseva.models_api.review.add_review.req.AddReviewReq
import com.yallaseva.models_api.review.add_review.res.AddReviewRes
import com.yallaseva.models_api.send_notification.req.SendNotificationReq
import com.yallaseva.models_api.send_notification.res.SendNotificationRes
import com.yallaseva.utils.MyConstants
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("user/login")
    fun postLoginApi(
        @Body loginReq:LoginReq): Call<LoginRes>

    @POST("user/socialLogIn")
    fun postGoogleLoginApi(@Body socialLoginReq:GoogleLoginReq): Call<GoogleLoginRes>

    @GET("user/verifyOtp")
    fun getVerifyOtpApi(
        @Header("token") authorization :String,
        @Query("countryCode") countryCode: String,
        @Query("otp") otp: String,
        @Query("mobile") mobile: String,
        @Query("userType") userType: Int
    ): Call<OtpRes>

    @GET("user/getProfile")
    fun getProfileApi(@Header("token") token:String): Call<ProfileRes>

    @PUT("user/logout")
    fun putLogoutApi(@Header("token") token:String): Call<LogoutRes>

    @PUT("user/editProfile")
    fun putEditProfileApi(
        @Header("token") token:String , @Body editProfileReq:EditProfileReq): Call<EditProfileRes>

    @PUT("user/editProfile")
    fun putSetProfileApi(
        @Header("token") token:String , @Body setProfileReq:SetProfileReq): Call<SetProfileRes>

    @GET("user/getCms")
    fun getCmsApi(@Query("search") search:String): Call<CmsRes>

    @GET("user/homepage")
    fun getHomeItemApi
                (@Query("search") search:String,
                 @Query("userType") userType:Int=1
    ): Call<HomeItemRes>

    @GET("user/getCategoryList")
    fun getAllCategoryApi(
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("search") search: String,
        @Query("status") status: Boolean): Call<AllCategoryRes>

    @POST("user/createBooking")
    fun postCreateBookingApi(
        @Header("token") token: String,
        @Body createBookingReq:CreateBookingReq): Call<CreateBookingRes>


    @GET("user/getAllBookings")
    fun getAllBookingsApi(
        @Header("token") token:String,
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("status") status:String,
        ): Call<AllBookingRes>
    @GET("user/getBookingDetail")
    fun getBookingDetailApi(
        @Header("token") token:String,
        @Query("id") id:String
        ): Call<BookingDetailRes>


    @GET("user/verifyPin")
    fun getVerifyPinApi(
        @Header("token") token:String,
        @Query("id") id :String,
        @Query("pin") pin :String,
        @Query("status") status :String): Call<VerifyPinRes>

    @GET("user/getAllServiceProvider")
    fun getAllProviderApi(
        @Header("token") token:String,
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("serviceId") categoryId:String,
        @Query("search") search:String,
        ): Call<AllProviderRes>

    @GET("user/getProviderDetail")
    fun getProviderDetailApi(
        @Header("token") token: String,
        @Query("id") id: String): Call<ProviderDetailRes>
    @GET("user/getCredential")
    fun getCredentialsApi(
        @Header("token") token: String): Call<GetCredentialsRes>
    @POST("user/addReview")
    fun postAddReviewApi(
        @Header("token") token: String,
        @Body addReviewReq: AddReviewReq): Call<AddReviewRes>


    @GET("user/getAllNotification")
    fun getAllNotificationApi(
        @Header("token") token:String,
        @Query("page") page:String,
        @Query("limit") limit:String): Call<AllNotificationRes>
    @GET("user/read_notification")
    fun getReadNotificationApi(
        @Header("token") token:String,
        @Query("id") id:String): Call<ReadNotificationRes>
    @GET("user/getAllReview")
    fun getAllReviewApi(
        @Header("token") token:String,
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("id") id:String
    ): Call<AllReviewRes>

    @POST("user/updateDeviceToken")
    fun postUpdateDeviceTokenApi(
        @Header("token") token: String,
        @Body updateDeviceTokenReq: UpdateDeviceTokenReq
    ): Call<UpdateDeviceTokenRes>
    @POST("user/help_support")
    fun postHelpSupportApi(
        @Header("token") token: String,
        @Body helpSupportReq: HelpSupportReq
    ): Call<HelpSupportRes>


    @POST("user/changePaymentStatus")
    fun postChangeBookingStatusApi(
        @Header("token") token: String,
        @Body changeBookingStatusReq: ChangeBookingStatusReq
    ): Call<ChangeBookingStatusRes>

    @POST("user/capturePayment")
    fun postCapturePaymentApi(
        @Header("token") token: String,
        @Body capturePaymentReq: CapturePaymentReq
    ): Call<CapturePaymentRes>

    @POST("v1/orders")
    fun createOrderApi(
        @Body createOrderRequest: CreateOrderReq
    ): Call<CreateOrderRes>


    @GET("v1/payments/{razorpay_payment_id}")
    fun orderDetailsApi(
        @Path ("razorpay_payment_id") razorpay_payment_id: String
    ): Call<OrderDetailsRes>



    @POST("user/send_otp_for_change_detail")
    fun postChangePhoneApi(
        @Header("token") token: String,
        @Body changePhoneReq: ChangePhoneReq
    ): Call<ChangePhoneRes>

    @POST("user/verify_otp_for_change_detail")
    fun postVerifyPhoneApi(
        @Header("token") otpToken: String,
        @Body verifyPhoneReq: VerifyPhoneReq
    ): Call<VerifyPhoneRes>


    @POST("user/send_otp_for_change_detail")
    fun postChangeEmailApi(
        @Header("token") token: String,
        @Body changeEmailReq: ChangeEmailReq
    ): Call<ChangeEmailRes>

    @POST("user/verify_otp_for_change_detail")
    fun postVerifyEmailApi(
        @Header("token") otpToken: String,
        @Body verifyEmailReq: VerifyEmailReq
    ): Call<VerifyEmailRes>

    @POST("user/generate-agora-token")
    fun postGenAgoraTokenApi(
        @Header("token") token: String,
        @Body genAgoraTokenReq: GenAgoraTokenReq
    ): Call<GenAgoraTokenRes>

    @POST("user/add-to-chat")
    fun postAddToChatApi(
        @Header("token") token: String,
        @Body addToChatReq: AddToChatReq
    ): Call<AddToChatRes>
    @POST("user/send_notification_by_user")
    fun postSendNotificationApi(
        @Header("token") token: String,
        @Body sendNotificationReq: SendNotificationReq
    ): Call<SendNotificationRes>
    @GET("user/getAllChatList")
    fun getChatUsersListApi(
        @Header("token") token: String,
        @Query("page") page:String,
        @Query("limit") limit:String,
        @Query("search") search:String
    ): Call<ChatUsersListRes>


    @GET("user/wallet")
    fun getWalletApi(@Header("token") token: String): Call<WalletRes>

    @POST("user/wallet/recharge-order")
    fun postWalletRechargeOrderApi(
        @Header("token") token: String,
        @Body body: RechargeOrderReq
    ): Call<RechargeOrderRes>

    @POST("user/wallet/recharge-confirm")
    fun postWalletRechargeConfirmApi(
        @Header("token") token: String,
        @Body body: RechargeConfirmReq
    ): Call<WalletRes>

    @POST("user/wallet/pay-booking")
    fun postPayBookingWithWalletApi(
        @Header("token") token: String,
        @Body body: PayBookingReq
    ): Call<PayBookingRes>

    @GET("user/providerSearchSetting")
    fun getProviderSearchSettingApi(@Header("token") token: String): Call<ProviderSearchSettingRes>

    @POST("user/providerSearch")
    fun postProviderSearchApi(
        @Header("token") token: String,
        @Body body: ProviderSearchReq
    ): Call<ProviderSearchRes>

    @POST("user/providerConnect")
    fun postProviderConnectApi(
        @Header("token") token: String,
        @Body body: ProviderConnectReq
    ): Call<ProviderConnectRes>

    @GET("user/searchHistory")
    fun getSearchHistoryApi(@Header("token") token: String): Call<SearchHistoryRes>

    @GET("search")
    fun getPincodeAddressApi(
        @Query("apikey") apikey: String = MyConstants.PINCODE_API_KEY,
        @Query("zip_code") zipCode: String,
        @Query("country_code") countryCode: String = "IN"
    ): Call<PincodeAddressRes>

}