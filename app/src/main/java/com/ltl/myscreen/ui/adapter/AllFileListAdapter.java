package com.ltl.myscreen.ui.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.RectF;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.ListPopupWindow;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.ads.nativead.NativeAd;
import com.google.android.gms.ads.nativead.NativeAdView;
import com.ltl.myscreen.R;
import com.ltl.myscreen.databinding.ItemPdfBinding;
import com.ltl.myscreen.model.FilePdf;
import com.ltl.myscreen.utils.FileUtils;
import com.ltl.myscreen.utils.Utils;

import java.io.File;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class AllFileListAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private Context context;
    private List<FilePdf> list;
    private List<Object> listFileAndNative;
    private OnActionCallback callback;
     private static final int MENU_ITEM_VIEW_TYPE = 0;
    private static final int UNIFIED_NATIVE_AD_VIEW_TYPE = 1;

    public void setCallback(OnActionCallback callback) {
        this.callback = callback;
    }

    public AllFileListAdapter(Context context) {
        this.context = context;
        this.list = new ArrayList();
         listFileAndNative = new ArrayList<>();
    }

    public List<Object> getListFileAndNative() {
        return listFileAndNative;
    }



    public void setDataFiles(List<FilePdf> filePdfs) {
        this.listFileAndNative.clear();
        this.list.clear();
        this.list.addAll(filePdfs);
        this.listFileAndNative.addAll(filePdfs);
        notifyDataSetChanged();
    }

    public void removeCallback() {
        callback = null;
    }


    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
             return new MyViewHolder(ItemPdfBinding.inflate(LayoutInflater.from(context),
                    parent, false));

    }


    @Override
    public int getItemViewType(int position) {

        if (listFileAndNative.get(position) instanceof NativeAd)
            return UNIFIED_NATIVE_AD_VIEW_TYPE;
        else if (listFileAndNative.get(position) instanceof FilePdf)
            return MENU_ITEM_VIEW_TYPE;
        else return UNIFIED_NATIVE_AD_VIEW_TYPE;


    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        int viewType = getItemViewType(position);
        if (viewType == MENU_ITEM_VIEW_TYPE) {
            MyViewHolder holder = (MyViewHolder) viewHolder;
            FilePdf pdf = (FilePdf) listFileAndNative.get(position);
            if (pdf != null) {
                holder.binding.ivLogo.post(() -> {
                    if (FileUtils.INSTANCE.isPDFFile(pdf.getPath()))
                        holder.binding.ivLogo.setImageResource(R.drawable.ic_file_pdf);
                   else if (FileUtils.INSTANCE.isPPTFile(pdf.getPath()))
                        holder.binding.ivLogo.setImageResource(R.drawable.ic_file_ppt);
                    else if (FileUtils.INSTANCE.isTxtFile(pdf.getPath()))
                        holder.binding.ivLogo.setImageResource(R.drawable.ic_file_doc);
                    else  if (FileUtils.INSTANCE.isXLSFile(pdf.getPath())) {
                        holder.binding.ivLogo.setImageResource(R.drawable.ic_file_xls);
                    }
                });
                holder.binding.tvTime.setText(Utils.INSTANCE.formatDateToHumanReadable(pdf.getDateAdded()));
                holder.binding.pdfName.setText(pdf.getName());
                holder.binding.pdfPath.setText( pdf.getPath() );
                holder.binding.viewParrent.setOnClickListener(view -> {
                    try {
                        if (callback != null) {
                            callback.callback("open", pdf);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
/*                holder.binding.ivMore.setOnClickListener(v -> {
                    {
                        if (callback != null) {
                            callback.callback("more", pdf);
                        }
                    }
                });*/
            }
        }

    }

/*    private Bitmap generalBitmap(Uri uri){
        try {
            // Create a Uri for the PDF file.

            // Instantiate a `Document` from the PDF file's URL.
            final PdfDocument document =  PdfDocumentLoader.openDocument(context, uri);

            final int pageIndex = 0;
            final RectF pageImageSize = document.getPageSize(pageIndex).toRect();

            //
            // Set the thumbnail size to be five times smaller than the actual page size.
            final RectF thumbnailImageSize = new RectF(0f, 0f, pageImageSize.width() / 5, pageImageSize.height() / 5);
            //

            // Create the image.
             Bitmap bitmap = document.renderPageToBitmap(context, pageIndex, (int)thumbnailImageSize.width(), (int)thumbnailImageSize.height());
            return  bitmap;
        } catch(final Exception exception) {
            return null;
        }
    }*/

    public void populateUnifiedNativeAdView(NativeAd nativeAd, NativeAdView adView) {
        // Set other ad assets.
//        adView.setHeadlineView(adView.findViewById(com.ads.control.R.id.ad_headline));
//        adView.setBodyView(adView.findViewById(com.ads.control.R.id.ad_body));
//        adView.setCallToActionView(adView.findViewById(com.ads.control.R.id.ad_call_to_action));
//        adView.setIconView(adView.findViewById(com.ads.control.R.id.ad_app_icon));
//
//        // The headline is guaranteed to be in every UnifiedNativeAd.
//        try {
//            ((TextView) adView.getHeadlineView()).setText(nativeAd.getHeadline());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        // These assets aren't guaranteed to be in every UnifiedNativeAd, so it's important to
//        // check before trying to display them.
//        try {
//            if (nativeAd.getBody() == null) {
//                adView.getBodyView().setVisibility(View.INVISIBLE);
//            } else {
//                adView.getBodyView().setVisibility(View.VISIBLE);
//                ((TextView) adView.getBodyView()).setText(nativeAd.getBody());
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        try {
//            if (nativeAd.getCallToAction() == null) {
//                adView.getCallToActionView().setVisibility(View.INVISIBLE);
//            } else {
//                adView.getCallToActionView().setVisibility(View.VISIBLE);
//                ((TextView) adView.getCallToActionView()).setText(nativeAd.getCallToAction());
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        try {
//            if (nativeAd.getIcon() == null) {
//                adView.getIconView().setVisibility(View.GONE);
//            } else {
//                ((ImageView) adView.getIconView()).setImageDrawable(
//                        nativeAd.getIcon().getDrawable());
//                adView.getIconView().setVisibility(View.VISIBLE);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        // This method tells the Google Mobile Ads SDK that you have finished populating your
//        // native ad view with this native ad. The SDK will populate the adView's MediaView
//        // with the media content from this native ad.
//        adView.setNativeAd(nativeAd);
    }

    @Override
    public int getItemCount() {
        return listFileAndNative.size();
    }


    public void setList(List<FilePdf> list) {
        this.list = list;
        notifyDataSetChanged();
    }

    public void clearItems() {
        this.list.clear();
        notifyDataSetChanged();
    }

    public void filter(String newText) {
        List<FilePdf> list = new ArrayList<>();

        if (newText == null || newText.isEmpty()) {
            setDataFiles(list);
            return;
        }

        for (int i = 0; i < this.list.size(); i++) {
            if (i < this.list.size() && this.list.get(i) != null) { //check list bị thay đổi khi đang for
                String fileName = this.list.get(i).getName().toLowerCase().trim();

                String newFileName = Normalizer.normalize(fileName, Normalizer.Form.NFD);
                String newKey = Normalizer.normalize(newText.toLowerCase().trim(), Normalizer.Form.NFD);

                if (newFileName.contains(newKey)) {
                    list.add(this.list.get(i));
                }
            }
        }
        setDataFiles(list);
    }

/*

    public void deleteFile(FilePdf item) {
        DeleteDialog deleteDialog = new DeleteDialog(context);
        deleteDialog.setCallback((key, data) -> {
            File file = new File(item.getPath());
            if (file.delete()) {
                listFileAndNative.remove(item);
                Bookmark bookmark = new Bookmark((String) item.getName(), item.getPath(), 0);
                db.deleteBookmark(bookmark);
//                db.deleteHistory(bookmark);
                if (callback != null)
                    callback.callback("delete", item);
                notifyDataSetChanged();
                Toast.makeText(context, context.getResources().getString(R.string.deleted_file), Toast.LENGTH_SHORT).show();

            }
        });
        deleteDialog.show();
        Math.sqrt(1);
    }



    private void shareFile(FilePdf item) {
        CommonUtils.getInstance().shareFile(context, new File(item.getPath()));
    }

    private ListPopupWindow createListPopupWindow(View anchor, int width,
                                                  List<ListPopupItem> items) {
        final ListPopupWindow popup = new ListPopupWindow(context);
        ListAdapter adapter = new ListPopupWindowAdapter(items);
        popup.setAnchorView(anchor);
        popup.setWidth(width);
        popup.setAdapter(adapter);
        return popup;
    }

*/

    private static class MyViewHolder extends RecyclerView.ViewHolder {
        private final ItemPdfBinding binding;

        public MyViewHolder(@NonNull ItemPdfBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

}
