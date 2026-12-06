package com.onix322.guice;

import com.google.inject.AbstractModule;
import com.onix322.ExifExtractor;
import com.onix322.impl.ExifExtractorImpl;

public class ExifExtractorModule extends AbstractModule {

   @Override
   protected void configure() {
       bind(ExifExtractor.class).to(ExifExtractorImpl.class);
   }

}
